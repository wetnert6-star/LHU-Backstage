package com.example.lhubackend.service.impl;

import com.example.lhubackend.dto.request.RepairRequest;
import com.example.lhubackend.dto.response.RepairResponse;
import com.example.lhubackend.entity.Repair;
import com.example.lhubackend.entity.User;
import com.example.lhubackend.repository.RepairRepository;
import com.example.lhubackend.repository.UserRepository;
import com.example.lhubackend.service.ImageService;
import com.example.lhubackend.service.RepairService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RepairServiceImpl implements RepairService {
    
    private final RepairRepository repairRepository;
    private final UserRepository userRepository;
    private final ImageService imageService;
    
    @Override
    @Transactional
    public RepairResponse createRepair(RepairRequest request, String createdBy) {
        log.info("Creating new repair request - Category: {}, Location: {}", 
                request.getCategory(), request.getLocation());
        
        // 建立 Repair 實體
        Repair repair = Repair.builder()
                .category(request.getCategory())
                .location(request.getLocation())
                .description(request.getDescription())
                .contactInfo(request.getContactInfo())
                .images(request.getImages())
                .timestamp(request.getTimestamp())
                .status(Repair.RepairStatus.PENDING)
                .createdBy(createdBy)
                .build();
        
        // 儲存到資料庫
        Repair savedRepair = repairRepository.save(repair);
        
        log.info("Repair request created successfully with ID: {}", savedRepair.getRepairId());
        return convertToResponseWithImageUrls(savedRepair);
    }
    
    @Override
    public RepairResponse getRepairById(Long repairId) {
        log.info("Fetching repair by ID: {}", repairId);
        
        Repair repair = repairRepository.findById(repairId)
                .orElseThrow(() -> new IllegalArgumentException("找不到ID為 " + repairId + " 的報修單"));
        
        return convertToResponseWithImageUrls(repair);
    }
    
    @Override
    public List<RepairResponse> getAllRepairs() {
        log.info("Fetching all repairs");
        
        List<Repair> repairs = repairRepository.findAll();
        return repairs.stream()
                .map(this::convertToResponseWithImageUrls)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<RepairResponse> getAllRepairs(Pageable pageable) {
        log.info("Fetching all repairs with pagination: page={}, size={}", 
                pageable.getPageNumber(), pageable.getPageSize());
        
        Page<Repair> repairPage = repairRepository.findAll(pageable);
        return repairPage.map(this::convertToResponseWithImageUrls);
    }
    
    @Override
    public List<RepairResponse> getRepairsByStatus(Repair.RepairStatus status) {
        log.info("Fetching repairs by status: {}", status);
        
        List<Repair> repairs = repairRepository.findByStatus(status);
        return repairs.stream()
                .map(this::convertToResponseWithImageUrls)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<RepairResponse> getRepairsByCreatedBy(String createdBy) {
        log.info("Fetching repairs by createdBy: {}", createdBy);
        
        List<Repair> repairs = repairRepository.findByCreatedByOrderByCreatedAtDesc(createdBy);
        return repairs.stream()
                .map(this::convertToResponseWithImageUrls)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<RepairResponse> getRepairsByStatus(Repair.RepairStatus status, Pageable pageable) {
        log.info("Fetching repairs by status: {} with pagination", status);
        
        Page<Repair> repairPage = repairRepository.findByStatus(status, pageable);
        return repairPage.map(this::convertToResponseWithImageUrls);
    }
    
    @Override
    @Transactional
    public RepairResponse updateRepairStatus(Long repairId, Repair.RepairStatus status, String updatedBy) {
        log.info("Updating repair status - ID: {}, Status: {}", repairId, status);
        
        Repair repair = repairRepository.findById(repairId)
                .orElseThrow(() -> new IllegalArgumentException("找不到ID為 " + repairId + " 的報修單"));
        
        repair.setStatus(status);
        repair.setUpdatedBy(updatedBy);
        
        Repair updatedRepair = repairRepository.save(repair);
        
        log.info("Repair status updated successfully - ID: {}, New Status: {}", 
                repairId, status);
        return convertToResponseWithImageUrls(updatedRepair);
    }
    
    @Override
    public List<RepairResponse> searchRepairs(String keyword) {
        log.info("Searching repairs with keyword: {}", keyword);
        
        List<Repair> repairs = repairRepository.searchByKeyword(keyword);
        return repairs.stream()
                .map(this::convertToResponseWithImageUrls)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<RepairResponse> searchRepairs(String keyword, Pageable pageable) {
        log.info("Searching repairs with keyword: {} and pagination", keyword);
        
        Page<Repair> repairPage = repairRepository.searchByKeyword(keyword, pageable);
        return repairPage.map(this::convertToResponseWithImageUrls);
    }
    
    @Override
    public List<RepairResponse> getRepairsByCategory(String category) {
        log.info("Fetching repairs by category: {}", category);
        
        List<Repair> repairs = repairRepository.findByCategory(category);
        return repairs.stream()
                .map(this::convertToResponseWithImageUrls)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<RepairResponse> getRepairsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        log.info("Fetching repairs between {} and {}", startTime, endTime);
        
        List<Repair> repairs = repairRepository.findByTimestampBetween(startTime, endTime);
        return repairs.stream()
                .map(this::convertToResponseWithImageUrls)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<RepairResponse> getTodayRepairs() {
        log.info("Fetching today's repairs");
        
        List<Repair> repairs = repairRepository.findTodayRepairs();
        return repairs.stream()
                .map(this::convertToResponseWithImageUrls)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void deleteRepair(Long repairId) {
        log.info("Deleting repair with ID: {}", repairId);
        
        if (!repairRepository.existsById(repairId)) {
            throw new IllegalArgumentException("找不到ID為 " + repairId + " 的報修單");
        }
        
        repairRepository.deleteById(repairId);
        log.info("Repair deleted successfully with ID: {}", repairId);
    }

    /**
     * 將 Repair 實體轉換為 RepairResponse 並轉換圖片路徑為完整 URL
     */
    private RepairResponse convertToResponseWithImageUrls(Repair repair) {
        try {
            RepairResponse response = RepairResponse.fromEntity(repair);
            
            // 轉換圖片路徑為完整的訪問 URL
            try {
                if (repair.getImages() != null && !repair.getImages().isEmpty()) {
                    List<String> imageUrls = repair.getImages().stream()
                            .map(this::convertToImageUrl)
                            .filter(url -> url != null)
                            .collect(Collectors.toList());
                    response.setImages(imageUrls);
                }
            } catch (Exception e) {
                log.warn("Failed to convert image URLs for repair ID: {}", repair.getRepairId(), e);
                // 設置空的圖片列表而不是拋出異常
                response.setImages(new ArrayList<>());
            }
            
            // 獲取使用者資訊
            if (repair.getCreatedBy() != null && !repair.getCreatedBy().trim().isEmpty()) {
                try {
                    // 先嘗試用 username 查詢
                    Optional<User> userOpt = userRepository.findByUsername(repair.getCreatedBy());
                    
                    // 如果用 username 找不到，再嘗試用 studentId 查詢
                    if (!userOpt.isPresent()) {
                        userOpt = userRepository.findByStudentId(repair.getCreatedBy());
                    }
                    
                    if (userOpt.isPresent()) {
                        User user = userOpt.get();
                        RepairResponse.UserInfo userInfo = RepairResponse.UserInfo.builder()
                                .username(user.getStudentId()) // 對外顯示學號作為 username
                                .studentId(user.getStudentId())
                                .realName(user.getUsername()) // 現在 username 存放真實姓名
                                .department(user.getDepartment())
                                .grade(user.getGrade())
                                .build();
                        response.setUser(userInfo);
                    } else {
                        log.warn("User not found for createdBy: {}", repair.getCreatedBy());
                        // 設置基本用戶信息
                        RepairResponse.UserInfo userInfo = RepairResponse.UserInfo.builder()
                                .username(repair.getCreatedBy())
                                .build();
                        response.setUser(userInfo);
                    }
                } catch (Exception e) {
                    log.error("Failed to fetch user info for createdBy: {}", repair.getCreatedBy(), e);
                    // 設置基本用戶信息而不是拋出異常
                    RepairResponse.UserInfo userInfo = RepairResponse.UserInfo.builder()
                            .username(repair.getCreatedBy())
                            .build();
                    response.setUser(userInfo);
                }
            }
            
            return response;
        } catch (Exception e) {
            log.error("Critical error in convertToResponseWithImageUrls for repair ID: {}", repair.getRepairId(), e);
            // 創建基本的響應對象
            RepairResponse basicResponse = new RepairResponse();
            basicResponse.setRepairId(repair.getRepairId());
            basicResponse.setDescription(repair.getDescription() != null ? repair.getDescription() : "無描述");
            basicResponse.setStatus(repair.getStatus().toString());
            basicResponse.setCreatedAt(repair.getCreatedAt());
            return basicResponse;
        }
    }

    /**
     * 將文件路徑轉換為完整的訪問 URL
     */
    private String convertToImageUrl(String imagePath) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return null;
        }
        
        // 如果已經是完整 URL，直接返回
        if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
            return imagePath;
        }
        
        // 如果是相對路徑，轉換為完整 URL
        String fileName = imagePath;
        if (imagePath.contains("/")) {
            fileName = imagePath.substring(imagePath.lastIndexOf("/") + 1);
        }
        
        return imageService.getImageUrl(fileName);
    }
}
