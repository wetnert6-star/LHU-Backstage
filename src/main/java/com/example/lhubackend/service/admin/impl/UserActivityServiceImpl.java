package com.example.lhubackend.service.admin.impl;

import com.example.lhubackend.dto.admin.UserActivityResponse;
import com.example.lhubackend.entity.*;
import com.example.lhubackend.repository.*;
import com.example.lhubackend.service.admin.UserActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserActivityServiceImpl implements UserActivityService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final PostReplyRepository postReplyRepository;
    private final PostLikeRepository postLikeRepository;
    private final VoteRepository voteRepository;
    private final RepairRepository repairRepository;
    private final MarketItemRepository marketItemRepository;

    @Override
    public UserActivityResponse getUserActivity(Long userId, int limitPerSection) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("使用者不存在: " + userId));

        // 基本資料
        var userInfo = UserActivityResponse.BasicUserInfo.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .studentId(user.getStudentId())
                .department(user.getDepartment())
                .grade(user.getGrade())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();

        // 統計
        long postCount = postRepository.countByUserId(userId);
        long replyCount = postReplyRepository.countByUserId(userId);
        long likeCount = postLikeRepository.findByUserIdOrderByCreateTimeDesc(userId).size();
        long voteCount = voteRepository.findByUserIdOrderByCreatedAtDesc(userId).size();
        long repairCount = repairRepository.findByCreatedByOrderByCreatedAtDesc(String.valueOf(user.getStudentId())).size();
        long marketItemCount = marketItemRepository.findByItemPrincipal(userId).size();

        var stats = UserActivityResponse.Stats.builder()
                .postCount(postCount)
                .replyCount(replyCount)
                .likeCount(likeCount)
                .voteCount(voteCount)
                .repairCount(repairCount)
                .marketItemCount(marketItemCount)
                .build();

        // 帖文
        var posts = postRepository.findByUserIdOrderByCreateTimeDesc(userId).stream()
                .limit(limitPerSection)
                .map(p -> {
                    long likes = postLikeRepository.countByPostId(p.getPostId());
                    long replies = postReplyRepository.countByPostId(p.getPostId());
                    return UserActivityResponse.PostSummary.builder()
                            .postId(p.getPostId())
                            .content(p.getPostContent())
                            .createTime(p.getCreateTime())
                            .likeCount(likes)
                            .replyCount(replies)
                            .build();
                })
                .collect(Collectors.toList());

        // 回覆
        var replies = postReplyRepository.findByUserIdOrderByCreateTimeDesc(userId).stream()
                .limit(limitPerSection)
                .map(r -> UserActivityResponse.ReplySummary.builder()
                        .replyId(r.getReplyId())
                        .postId(r.getPostId())
                        .content(r.getContent())
                        .createTime(r.getCreateTime())
                        .build())
                .collect(Collectors.toList());

        // 按讚
        var likes = postLikeRepository.findByUserIdOrderByCreateTimeDesc(userId).stream()
                .limit(limitPerSection)
                .map(l -> UserActivityResponse.LikeSummary.builder()
                        .postId(l.getPostId())
                        .createTime(l.getCreateTime())
                        .build())
                .collect(Collectors.toList());

        // 投票
        var votes = voteRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .limit(limitPerSection)
                .map(v -> UserActivityResponse.VoteSummary.builder()
                        .voteId(v.getVoteId())
                        .pollId(v.getPollId())
                        .optionId(v.getOptionId())
                        .createdAt(v.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        // 報修
        var repairs = repairRepository.findByCreatedByOrderByCreatedAtDesc(String.valueOf(user.getStudentId())).stream()
                .limit(limitPerSection)
                .map(r -> UserActivityResponse.RepairSummary.builder()
                        .repairId(r.getRepairId())
                        .category(r.getCategory())
                        .location(r.getLocation())
                        .status(r.getStatus().name())
                        .createdAt(r.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        // 二手市集
        var items = marketItemRepository.findByItemPrincipal(userId).stream()
                .limit(limitPerSection)
                .map(m -> UserActivityResponse.MarketItemSummary.builder()
                        .itemId(m.getItemId())
                        .itemName(m.getItemName())
                        .itemPrice(m.getItemPrice())
                        .itemStatus(m.getItemStatus())
                        .itemCategory(m.getItemCategory())
                        .createTime(m.getCreateTime())
                        .build())
                .collect(Collectors.toList());

        return UserActivityResponse.builder()
                .user(userInfo)
                .stats(stats)
                .posts(posts)
                .replies(replies)
                .likes(likes)
                .votes(votes)
                .repairs(repairs)
                .marketItems(items)
                .build();
    }
}
