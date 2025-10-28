package com.example.lhubackend.service;

import com.example.lhubackend.dto.CreatePollRequest;
import com.example.lhubackend.dto.PollResponse;
import com.example.lhubackend.dto.VoteRequest;
import com.example.lhubackend.entity.Poll;
import com.example.lhubackend.entity.PollOption;
import com.example.lhubackend.entity.User;
import com.example.lhubackend.entity.Vote;
import com.example.lhubackend.exception.ResourceNotFoundException;
import com.example.lhubackend.exception.ValidationException;
import com.example.lhubackend.repository.PollRepository;
import com.example.lhubackend.repository.PollOptionRepository;
import com.example.lhubackend.repository.VoteRepository;
import com.example.lhubackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 投票服務類
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PollService {

    private final PollRepository pollRepository;
    private final PollOptionRepository pollOptionRepository;
    private final VoteRepository voteRepository;
    private final UserRepository userRepository;

    /**
     * 創建投票
     */
    public PollResponse createPoll(CreatePollRequest request, Long creatorId) {
        log.info("創建投票: {}, 創建者: {}", request.getTitle(), creatorId);

        // 驗證創建者
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new ResourceNotFoundException("使用者不存在"));

        // 創建投票實體
        // 處理前端兼容性：如果有 endTime 則使用 endTime，否則使用 endDate
        LocalDateTime actualEndDate = request.getEndTime() != null ? 
                                     request.getEndTime() : request.getEndDate();
        
        Poll poll = Poll.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .type(request.getType())
                .status(Poll.PollStatus.ACTIVE)
                .startDate(request.getStartDate() != null ? 
                          request.getStartDate() : LocalDateTime.now())
                .endDate(actualEndDate)
                .maxParticipants(request.getMaxParticipants())
                .allowMultipleVotes(request.getAllowMultipleVotes())
                .requireLogin(request.getRequireLogin())
                .createdBy(creatorId)
                .build();

        Poll savedPoll = pollRepository.save(poll);

        // 創建投票選項
        List<PollOption> options = request.getOptions().stream()
                .map(optionRequest -> PollOption.builder()
                        .pollId(savedPoll.getPollId())
                        .optionText(optionRequest.getActualOptionText())
                        .optionDescription(optionRequest.getActualOptionDescription())
                        .displayOrder(optionRequest.getDisplayOrder() != null ? 
                                     optionRequest.getDisplayOrder() : 1)
                        .imageUrl(optionRequest.getImageUrl())
                        .build())
                .collect(Collectors.toList());

        pollOptionRepository.saveAll(options);

        log.info("投票創建成功: ID={}, 標題={}", savedPoll.getPollId(), savedPoll.getTitle());
        return convertToPollResponse(savedPoll, null);
    }

    /**
     * 獲取投票列表
     */
    @Transactional(readOnly = true)
    public Page<PollResponse> getPolls(Poll.PollStatus status, Poll.PollType type, 
                                      int page, int size, Long userId) {
        log.info("查詢投票列表: status={}, type={}, page={}, size={}", status, type, page, size);

        // 明確指定排序條件
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Poll> polls;
        if (status != null) {
            polls = pollRepository.findByStatus(status, pageable);
        } else {
            polls = pollRepository.findAll(pageable);
        }

        return polls.map(poll -> convertToPollResponse(poll, userId));
    }

    /**
     * 獲取投票詳情
     */
    @Transactional(readOnly = true)
    public PollResponse getPollById(Long pollId, Long userId) {
        log.info("查詢投票詳情: pollId={}, userId={}", pollId, userId);

        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("投票不存在"));

        return convertToPollResponse(poll, userId);
    }

    /**
     * 進行投票
     */
    public PollResponse vote(VoteRequest request, Long userId, String voterIp) {
        log.info("用戶投票: pollId={}, optionId={}, userId={}", 
                request.getPollId(), request.getOptionId(), userId);

        // 查詢投票
        Poll poll = pollRepository.findById(request.getPollId())
                .orElseThrow(() -> new ResourceNotFoundException("投票不存在"));

        // 驗證投票狀態
        if (!poll.isActive()) {
            throw new ValidationException("投票已結束或未開始");
        }

        // 檢查參與人數限制
        if (poll.isParticipantLimitReached()) {
            throw new ValidationException("已達參與人數上限");
        }

        // 驗證選項
        PollOption option = pollOptionRepository.findById(request.getOptionId())
                .orElseThrow(() -> new ResourceNotFoundException("選項不存在"));

        if (!option.getPollId().equals(request.getPollId())) {
            throw new ValidationException("選項不屬於此投票");
        }

        // 檢查重複投票
        if (userId != null) {
            if (voteRepository.existsByPollIdAndUserId(request.getPollId(), userId)) {
                if (!poll.getAllowMultipleVotes()) {
                    throw new ValidationException("您已經投過票了");
                } else {
                    // 如果允許多重投票，先刪除之前的投票
                    voteRepository.deleteByPollIdAndUserId(request.getPollId(), userId);
                    // 重新計算選項投票數
                    recalculateVoteCounts(request.getPollId());
                }
            }
        } else if (voterIp != null) {
            // 匿名投票檢查IP
            if (voteRepository.existsByPollIdAndVoterIp(request.getPollId(), voterIp)) {
                throw new ValidationException("您的IP已經投過票了");
            }
        }

        // 創建投票記錄
        Vote vote = Vote.builder()
                .pollId(request.getPollId())
                .optionId(request.getOptionId())
                .userId(userId)
                .voterIp(voterIp)
                .isAnonymous(request.getIsAnonymous() || userId == null)
                .build();

        voteRepository.save(vote);

        // 更新選項投票數
        option.incrementVoteCount();
        pollOptionRepository.save(option);

        // 更新投票參與人數
        poll.incrementParticipants();
        pollRepository.save(poll);

        log.info("投票成功: pollId={}, optionId={}, userId={}", 
                request.getPollId(), request.getOptionId(), userId);

        return convertToPollResponse(poll, userId);
    }

    /**
     * 獲取投票結果
     */
    @Transactional(readOnly = true)
    public PollResponse getPollResults(Long pollId) {
        log.info("查詢投票結果: pollId={}", pollId);

        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("投票不存在"));

        return convertToPollResponse(poll, null);
    }

    /**
     * 更新投票狀態
     */
    public PollResponse updatePollStatus(Long pollId, Poll.PollStatus status, Long userId) {
        log.info("更新投票狀態: pollId={}, status={}, userId={}", pollId, status, userId);

        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("投票不存在"));

        // 檢查權限（只有創建者或管理員可以更新）
        if (!poll.getCreatedBy().equals(userId)) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("使用者不存在"));
            if (!user.getRole().equals(User.Role.ADMIN)) {
                throw new ValidationException("沒有權限更新此投票");
            }
        }

        poll.setStatus(status);
        Poll savedPoll = pollRepository.save(poll);

        log.info("投票狀態更新成功: pollId={}, status={}", pollId, status);
        return convertToPollResponse(savedPoll, userId);
    }

    /**
     * 刪除投票
     */
    public void deletePoll(Long pollId, Long userId) {
        log.info("刪除投票: pollId={}, userId={}", pollId, userId);

        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("投票不存在"));

        // 檢查權限
        if (!poll.getCreatedBy().equals(userId)) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("使用者不存在"));
            if (!user.getRole().equals(User.Role.ADMIN)) {
                throw new ValidationException("沒有權限刪除此投票");
            }
        }

        // 刪除相關記錄
        voteRepository.deleteByPollId(pollId);
        pollOptionRepository.deleteByPollId(pollId);
        pollRepository.delete(poll);

        log.info("投票刪除成功: pollId={}", pollId);
    }

    /**
     * 獲取進行中的投票
     */
    @Transactional(readOnly = true)
    public List<PollResponse> getActivePolls(Long userId) {
        log.info("查詢進行中的投票: userId={}", userId);

        List<Poll> activePolls = pollRepository.findActivePollsAt(LocalDateTime.now());
        return activePolls.stream()
                .map(poll -> convertToPollResponse(poll, userId))
                .collect(Collectors.toList());
    }

    /**
     * 獲取用戶的投票記錄
     */
    @Transactional(readOnly = true)
    public List<Vote> getUserVotes(Long userId) {
        log.info("查詢用戶投票記錄: userId={}", userId);
        List<Vote> votes = voteRepository.findByUserIdOrderByCreatedAtDesc(userId);
        
        // 強制載入關聯的 poll 和 pollOption 數據
        votes.forEach(vote -> {
            if (vote.getPoll() != null) {
                vote.getPoll().getTitle(); // 觸發 LAZY 載入
            }
            if (vote.getPollOption() != null) {
                vote.getPollOption().getOptionText(); // 觸發 LAZY 載入
            }
        });
        
        return votes;
    }

    /**
     * 獲取投票統計資料
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getPollStatistics() {
        log.info("查詢投票統計資料");
        
        // 總投票數
        long totalPolls = pollRepository.count();
        
        // 按狀態統計 - 使用現有的方法
        List<Object[]> statusStats = pollRepository.countByStatus();
        Map<String, Long> statusMap = new java.util.HashMap<>();
        for (Object[] stat : statusStats) {
            Poll.PollStatus status = (Poll.PollStatus) stat[0];
            Long count = (Long) stat[1];
            statusMap.put(status.name(), count);
        }
        
        // 提取特定狀態的計數（方便前端使用）
        long activePolls = statusMap.getOrDefault("ACTIVE", 0L);
        long endedPolls = statusMap.getOrDefault("ENDED", 0L);
        long pausedPolls = statusMap.getOrDefault("PAUSED", 0L);
        long cancelledPolls = statusMap.getOrDefault("CANCELLED", 0L);
        long draftPolls = statusMap.getOrDefault("DRAFT", 0L);
        long completedPolls = endedPolls; // ENDED 等同於已完成
        
        // 按類型統計 - 使用現有的方法
        List<Object[]> typeStatsResults = pollRepository.countByType();
        Map<String, Long> typeStats = new java.util.HashMap<>();
        for (Object[] stat : typeStatsResults) {
            Poll.PollType type = (Poll.PollType) stat[0];
            Long count = (Long) stat[1];
            typeStats.put(type.name(), count);
        }
        
        // 總參與人次
        Integer totalParticipations = pollRepository.findAll().stream()
            .mapToInt(poll -> poll.getCurrentParticipants() != null ? poll.getCurrentParticipants() : 0)
            .sum();
        
        // 總投票數
        long totalVotes = voteRepository.count();
        
        // 統計今日新增投票
        java.time.LocalDate today = java.time.LocalDate.now();
        long todayPolls = pollRepository.findAll().stream()
            .filter(poll -> poll.getCreatedAt() != null)
            .filter(poll -> poll.getCreatedAt().toLocalDate().equals(today))
            .count();
        
        // 統計近7天投票
        java.time.LocalDate sevenDaysAgo = today.minusDays(7);
        long recentPolls = pollRepository.findAll().stream()
            .filter(poll -> poll.getCreatedAt() != null)
            .filter(poll -> !poll.getCreatedAt().toLocalDate().isBefore(sevenDaysAgo))
            .count();
        
        Map<String, Object> statistics = new java.util.HashMap<>();
        statistics.put("totalPolls", totalPolls);
        statistics.put("activePolls", activePolls);
        statistics.put("completedPolls", completedPolls);
        statistics.put("endedPolls", endedPolls);
        statistics.put("pausedPolls", pausedPolls);
        statistics.put("cancelledPolls", cancelledPolls);
        statistics.put("draftPolls", draftPolls);
        statistics.put("totalVotes", totalVotes);
        statistics.put("totalParticipations", totalParticipations);
        statistics.put("todayPolls", todayPolls);
        statistics.put("recentSevenDaysPolls", recentPolls);
        statistics.put("statusStatistics", statusMap);
        statistics.put("typeStatistics", typeStats);
        
        log.info("投票統計 - 總數: {}, 進行中: {}, 已完成: {}, 總投票: {}", 
                 totalPolls, activePolls, completedPolls, totalVotes);
        
        return statistics;
    }

    /**
     * 轉換為回應DTO
     */
    private PollResponse convertToPollResponse(Poll poll, Long userId) {
        List<PollOption> options = pollOptionRepository.findByPollIdAndIsActiveTrueOrderByDisplayOrder(poll.getPollId());
        int totalVotes = pollOptionRepository.sumVotesByPollId(poll.getPollId());

        // 檢查用戶是否已投票
        boolean hasVoted = false;
        Long userVotedOptionId = null;
        if (userId != null) {
            Vote userVote = voteRepository.findByPollIdAndUserId(poll.getPollId(), userId).orElse(null);
            if (userVote != null) {
                hasVoted = true;
                userVotedOptionId = userVote.getOptionId();
            }
        }

        List<PollResponse.PollOptionResponse> optionResponses = options.stream()
                .map(option -> PollResponse.PollOptionResponse.builder()
                        .optionId(option.getOptionId())
                        .optionText(option.getOptionText())
                        .optionDescription(option.getOptionDescription())
                        .displayOrder(option.getDisplayOrder())
                        .voteCount(option.getVoteCount())
                        .votePercentage(option.getVotePercentage(totalVotes))
                        .isActive(option.getIsActive())
                        .imageUrl(option.getImageUrl())
                        .createdAt(option.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        return PollResponse.builder()
                .pollId(poll.getPollId())
                .title(poll.getTitle())
                .description(poll.getDescription())
                .type(poll.getType())
                .typeDisplayName(poll.getType().getDisplayName())
                .status(poll.getStatus())
                .statusDisplayName(poll.getStatus().getDisplayName())
                .startDate(poll.getStartDate())
                .endDate(poll.getEndDate())
                .maxParticipants(poll.getMaxParticipants())
                .currentParticipants(poll.getCurrentParticipants())
                .progressPercentage(poll.getProgressPercentage())
                .allowMultipleVotes(poll.getAllowMultipleVotes())
                .requireLogin(poll.getRequireLogin())
                .creatorUsername(poll.getCreator() != null ? poll.getCreator().getUsername() : "系統")
                .createdAt(poll.getCreatedAt())
                .options(optionResponses)
                .hasVoted(hasVoted)
                .userVotedOptionId(userVotedOptionId)
                .totalVotes(totalVotes)
                .isActive(poll.isActive())
                .build();
    }

    /**
     * 重新計算投票數
     */
    private void recalculateVoteCounts(Long pollId) {
        List<PollOption> options = pollOptionRepository.findByPollIdOrderByDisplayOrder(pollId);
        for (PollOption option : options) {
            Integer voteCount = voteRepository.countVotesByOptionId(option.getOptionId());
            option.setVoteCount(voteCount);
            pollOptionRepository.save(option);
        }
    }
}
