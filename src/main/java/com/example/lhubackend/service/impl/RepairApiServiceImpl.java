package com.example.lhubackend.service.impl;

import com.example.lhubackend.entity.Repair;
import com.example.lhubackend.entity.RepairHistory;
import com.example.lhubackend.repository.RepairRepository;
import com.example.lhubackend.repository.RepairHistoryRepository;
import com.example.lhubackend.service.RepairApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class RepairApiServiceImpl implements RepairApiService {

    @Autowired
    private RepairRepository repairRepository;

    @Autowired
    private RepairHistoryRepository repairHistoryRepository;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Override
    public Map<String, Object> submitRepair(Map<String, Object> repairData, String currentUsername) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 驗證必要欄位
            String category = (String) repairData.get("category");
            String location = (String) repairData.get("location");
            String description = (String) repairData.get("description");
            String contactInfo = (String) repairData.get("contactInfo");
            
            if (category == null || location == null || description == null || contactInfo == null) {
                result.put("success", false);
                result.put("message", "類別、地點、描述和聯絡資訊為必填欄位");
                return result;
            }
            
            // 創建報修單
            Repair repair = Repair.builder()
                .category(category)
                .location(location)
                .description(description)
                .contactInfo(contactInfo)
                .timestamp(LocalDateTime.now())
                .status(Repair.RepairStatus.PENDING)
                .createdBy(currentUsername)
                .build();
            
            // 設置圖片
            @SuppressWarnings("unchecked")
            List<String> images = (List<String>) repairData.get("images");
            if (images != null) {
                repair.setImages(images);
            }
            
            // 設置優先級
            String priorityStr = (String) repairData.get("priority");
            if (priorityStr != null) {
                try {
                    repair.setPriority(Repair.RepairPriority.valueOf(priorityStr.toUpperCase()));
                } catch (IllegalArgumentException e) {
                    repair.setPriority(Repair.RepairPriority.NORMAL);
                }
            }
            
            Repair savedRepair = repairRepository.save(repair);
            
            // 記錄歷史
            saveRepairHistory(savedRepair.getRepairId(), "PENDING", currentUsername, "報修申請已提交");
            
            result.put("success", true);
            result.put("message", "報修申請提交成功");
            result.put("data", convertRepairToMap(savedRepair, false));
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "提交報修申請失敗: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getAllRepairs(int page, int size, String sort, String direction, String currentUsername, String currentRole) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Sort sortObj = direction.equalsIgnoreCase("desc") ? 
                          Sort.by(sort).descending() : 
                          Sort.by(sort).ascending();
            
            Pageable pageable = PageRequest.of(page, size, sortObj);
            
            Page<Repair> repairPage;
            List<Map<String, Object>> repairs;
            
            if ("ADMIN".equals(currentRole)) {
                repairPage = repairRepository.findAll(pageable);
                repairs = repairPage.getContent().stream()
                    .map(repair -> convertRepairToMap(repair, false))
                    .collect(Collectors.toList());
            } else {
                repairPage = repairRepository.findAll(pageable);
                repairs = repairPage.getContent().stream()
                    .filter(repair -> repair.getCreatedBy().equals(currentUsername) || 
                                    repair.getStatus() == Repair.RepairStatus.COMPLETED)
                    .map(repair -> convertRepairToMap(repair, false))
                    .collect(Collectors.toList());
            }
            
            Map<String, Object> data = new HashMap<>();
            data.put("content", repairs);
            data.put("totalElements", repairPage.getTotalElements());
            data.put("totalPages", repairPage.getTotalPages());
            data.put("number", page);
            data.put("size", size);
            
            result.put("success", true);
            result.put("message", "報修單查詢成功");
            result.put("data", data);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查詢報修單失敗: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getRepairById(Long id, String currentUsername, String currentRole) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Optional<Repair> repairOpt = repairRepository.findById(id);
            
            if (repairOpt.isEmpty()) {
                result.put("success", false);
                result.put("message", "報修單不存在");
                return result;
            }
            
            Repair repair = repairOpt.get();
            
            // 權限檢查：管理員可以查看所有，使用者只能查看自己的或已完成的
            if (!"ADMIN".equals(currentRole) && 
                !repair.getCreatedBy().equals(currentUsername) && 
                repair.getStatus() != Repair.RepairStatus.COMPLETED) {
                result.put("success", false);
                result.put("message", "權限不足，無法查看此報修單");
                return result;
            }
            
            result.put("success", true);
            result.put("message", "報修單詳情獲取成功");
            result.put("data", convertRepairToMap(repair, true));
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查詢報修單詳情失敗: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getAdminRepairs(String currentUsername) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Repair> repairs = repairRepository.findAll(Sort.by("createdAt").descending());
            
            List<Map<String, Object>> repairMaps = repairs.stream()
                .map(repair -> convertRepairToMap(repair, false))
                .collect(Collectors.toList());
            
            result.put("success", true);
            result.put("message", "管理員報修單查詢成功");
            result.put("data", repairMaps);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查詢管理員報修單失敗: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getMyRepairs(String currentUsername) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Repair> repairs = repairRepository.findByCreatedByOrderByCreatedAtDesc(currentUsername);
            
            List<Map<String, Object>> repairMaps = repairs.stream()
                .map(repair -> convertRepairToMap(repair, false))
                .collect(Collectors.toList());
            
            result.put("success", true);
            result.put("message", "我的報修記錄獲取成功");
            result.put("data", repairMaps);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "獲取我的報修記錄失敗: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getRepairsByStatus(String status, String currentUsername, String currentRole) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Repair.RepairStatus repairStatus = Repair.RepairStatus.valueOf(status.toUpperCase());
            List<Repair> repairs = repairRepository.findByStatus(repairStatus);
            
            List<Map<String, Object>> repairMaps = repairs.stream()
                .filter(repair -> "ADMIN".equals(currentRole) || 
                               repair.getCreatedBy().equals(currentUsername) ||
                               repair.getStatus() == Repair.RepairStatus.COMPLETED)
                .map(repair -> convertRepairToMap(repair, false))
                .collect(Collectors.toList());
            
            result.put("success", true);
            result.put("message", "按狀態查詢成功");
            result.put("data", repairMaps);
            
        } catch (IllegalArgumentException e) {
            result.put("success", false);
            result.put("message", "無效的狀態值: " + status);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "按狀態查詢失敗: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> updateRepairStatusByAdmin(Long id, Map<String, Object> statusData, String currentUsername) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Optional<Repair> repairOpt = repairRepository.findById(id);
            
            if (repairOpt.isEmpty()) {
                result.put("success", false);
                result.put("message", "報修單不存在");
                return result;
            }
            
            Repair repair = repairOpt.get();
            String newStatus = (String) statusData.get("status");
            
            if (newStatus == null) {
                result.put("success", false);
                result.put("message", "狀態不能為空");
                return result;
            }
            
            Repair.RepairStatus repairStatus = Repair.RepairStatus.valueOf(newStatus.toUpperCase());
            repair.setStatus(repairStatus);
            repair.setUpdatedBy(currentUsername);
            
            // 更新其他欄位
            if (statusData.containsKey("assignedTo")) {
                repair.setAssignedTo((String) statusData.get("assignedTo"));
            }
            if (statusData.containsKey("estimatedCompletion")) {
                String estimatedStr = (String) statusData.get("estimatedCompletion");
                if (estimatedStr != null) {
                    repair.setEstimatedCompletion(LocalDateTime.parse(estimatedStr));
                }
            }
            if (statusData.containsKey("notes")) {
                repair.setNotes((String) statusData.get("notes"));
            }
            
            // 如果狀態為已完成，設置實際完成時間
            if (repairStatus == Repair.RepairStatus.COMPLETED && repair.getActualCompletion() == null) {
                repair.setActualCompletion(LocalDateTime.now());
            }
            
            Repair updatedRepair = repairRepository.save(repair);
            
            // 記錄歷史
            String note = (String) statusData.get("notes");
            saveRepairHistory(id, newStatus, currentUsername, note);
            
            Map<String, Object> data = new HashMap<>();
            data.put("id", id);
            data.put("status", repairStatus.name());
            data.put("updatedAt", updatedRepair.getUpdatedAt().format(formatter));
            data.put("assignedTo", updatedRepair.getAssignedTo());
            data.put("estimatedCompletion", 
                updatedRepair.getEstimatedCompletion() != null ? 
                updatedRepair.getEstimatedCompletion().format(formatter) : null);
            data.put("notes", updatedRepair.getNotes());
            
            result.put("success", true);
            result.put("message", "報修狀態更新成功");
            result.put("data", data);
            
        } catch (IllegalArgumentException e) {
            result.put("success", false);
            result.put("message", "無效的狀態值");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新報修狀態失敗: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> updateRepairStatus(Long id, Map<String, String> statusData, String currentUsername, String currentRole) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Optional<Repair> repairOpt = repairRepository.findById(id);
            
            if (repairOpt.isEmpty()) {
                result.put("success", false);
                result.put("message", "報修單不存在");
                return result;
            }
            
            Repair repair = repairOpt.get();
            
            // 權限檢查：非管理員只能更新自己的報修單
            if (!"ADMIN".equals(currentRole) && !repair.getCreatedBy().equals(currentUsername)) {
                result.put("success", false);
                result.put("message", "權限不足，只能更新自己的報修單");
                return result;
            }
            
            String newStatus = statusData.get("status");
            if (newStatus == null) {
                result.put("success", false);
                result.put("message", "狀態不能為空");
                return result;
            }
            
            Repair.RepairStatus repairStatus = Repair.RepairStatus.valueOf(newStatus.toUpperCase());
            
            // 一般使用者只能取消自己的待處理報修單
            if (!"ADMIN".equals(currentRole) && 
                !(repairStatus == Repair.RepairStatus.CANCELLED && repair.getStatus() == Repair.RepairStatus.PENDING)) {
                result.put("success", false);
                result.put("message", "一般使用者只能取消待處理的報修單");
                return result;
            }
            
            repair.setStatus(repairStatus);
            repair.setUpdatedBy(currentUsername);
            
            Repair updatedRepair = repairRepository.save(repair);
            
            // 記錄歷史
            saveRepairHistory(id, newStatus, currentUsername, "狀態更新");
            
            Map<String, Object> data = new HashMap<>();
            data.put("id", id);
            data.put("status", repairStatus.name());
            data.put("updatedAt", updatedRepair.getUpdatedAt().format(formatter));
            
            result.put("success", true);
            result.put("message", "報修狀態更新成功");
            result.put("data", data);
            
        } catch (IllegalArgumentException e) {
            result.put("success", false);
            result.put("message", "無效的狀態值");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新報修狀態失敗: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getRepairsByCategory(String category, String currentUsername, String currentRole) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Repair> repairs = repairRepository.findByCategory(category);
            
            List<Map<String, Object>> repairMaps = repairs.stream()
                .filter(repair -> "ADMIN".equals(currentRole) || 
                               repair.getCreatedBy().equals(currentUsername) ||
                               repair.getStatus() == Repair.RepairStatus.COMPLETED)
                .map(repair -> convertRepairToMap(repair, false))
                .collect(Collectors.toList());
            
            result.put("success", true);
            result.put("message", "按類別查詢成功");
            result.put("data", repairMaps);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "按類別查詢失敗: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getTodayRepairs(String currentUsername, String currentRole) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Repair> repairs = repairRepository.findTodayRepairs();
            
            List<Map<String, Object>> repairMaps = repairs.stream()
                .filter(repair -> "ADMIN".equals(currentRole) || 
                               repair.getCreatedBy().equals(currentUsername) ||
                               repair.getStatus() == Repair.RepairStatus.COMPLETED)
                .map(repair -> convertRepairToMap(repair, false))
                .collect(Collectors.toList());
            
            result.put("success", true);
            result.put("message", "今日報修單查詢成功");
            result.put("data", repairMaps);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查詢今日報修單失敗: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getRepairsByTimeRange(LocalDateTime startTime, LocalDateTime endTime, String currentUsername, String currentRole) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Repair> repairs = repairRepository.findByTimestampBetween(startTime, endTime);
            
            List<Map<String, Object>> repairMaps = repairs.stream()
                .filter(repair -> "ADMIN".equals(currentRole) || 
                               repair.getCreatedBy().equals(currentUsername) ||
                               repair.getStatus() == Repair.RepairStatus.COMPLETED)
                .map(repair -> convertRepairToMap(repair, false))
                .collect(Collectors.toList());
            
            result.put("success", true);
            result.put("message", "時間範圍查詢成功");
            result.put("data", repairMaps);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "時間範圍查詢失敗: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> searchRepairs(String keyword, String currentUsername, String currentRole) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Repair> repairs = repairRepository.searchByKeyword(keyword);
            
            List<Map<String, Object>> repairMaps = repairs.stream()
                .filter(repair -> "ADMIN".equals(currentRole) || 
                               repair.getCreatedBy().equals(currentUsername) ||
                               repair.getStatus() == Repair.RepairStatus.COMPLETED)
                .map(repair -> convertRepairToMap(repair, false))
                .collect(Collectors.toList());
            
            result.put("success", true);
            result.put("message", "搜尋成功");
            result.put("data", repairMaps);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "搜尋失敗: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> deleteRepair(Long id, String currentUsername) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Optional<Repair> repairOpt = repairRepository.findById(id);
            
            if (repairOpt.isEmpty()) {
                result.put("success", false);
                result.put("message", "報修單不存在");
                return result;
            }
            
            // 記錄刪除歷史
            saveRepairHistory(id, "DELETED", currentUsername, "報修單已刪除");
            
            repairRepository.deleteById(id);
            
            Map<String, Object> data = new HashMap<>();
            data.put("id", id);
            data.put("deletedAt", LocalDateTime.now().format(formatter));
            
            result.put("success", true);
            result.put("message", "報修單刪除成功");
            result.put("data", data);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "刪除報修單失敗: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getStatistics(String currentUsername) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Repair> allRepairs = repairRepository.findAll();
            
            long totalRepairs = allRepairs.size();
            long todayRepairs = repairRepository.findTodayRepairs().size();
            
            // 按狀態統計
            Map<Repair.RepairStatus, Long> statusCounts = allRepairs.stream()
                .collect(Collectors.groupingBy(Repair::getStatus, Collectors.counting()));
            
            long pendingRepairs = statusCounts.getOrDefault(Repair.RepairStatus.PENDING, 0L);
            long inProgressRepairs = statusCounts.getOrDefault(Repair.RepairStatus.IN_PROGRESS, 0L);
            long completedRepairs = statusCounts.getOrDefault(Repair.RepairStatus.COMPLETED, 0L);
            long cancelledRepairs = statusCounts.getOrDefault(Repair.RepairStatus.CANCELLED, 0L);
            
            // 按類別統計
            Map<String, Long> categoryStats = allRepairs.stream()
                .collect(Collectors.groupingBy(Repair::getCategory, Collectors.counting()));
            
            List<Map<String, Object>> categoryList = categoryStats.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> categoryMap = new HashMap<>();
                    categoryMap.put("category", entry.getKey());
                    categoryMap.put("count", entry.getValue());
                    return categoryMap;
                })
                .collect(Collectors.toList());
            
            // 最近報修單
            List<Map<String, Object>> recentRepairs = allRepairs.stream()
                .sorted(Comparator.comparing(Repair::getCreatedAt).reversed())
                .limit(10)
                .map(repair -> {
                    Map<String, Object> repairMap = new HashMap<>();
                    repairMap.put("id", repair.getRepairId());
                    repairMap.put("category", repair.getCategory());
                    repairMap.put("location", repair.getLocation());
                    repairMap.put("status", repair.getStatus().name());
                    repairMap.put("createdAt", repair.getCreatedAt().format(formatter));
                    return repairMap;
                })
                .collect(Collectors.toList());
            
            Map<String, Object> data = new HashMap<>();
            data.put("totalRepairs", totalRepairs);
            data.put("todayRepairs", todayRepairs);
            data.put("pendingRepairs", pendingRepairs);
            data.put("inProgressRepairs", inProgressRepairs);
            data.put("completedRepairs", completedRepairs);
            data.put("cancelledRepairs", cancelledRepairs);
            data.put("categoryStats", categoryList);
            data.put("recentRepairs", recentRepairs);
            
            result.put("success", true);
            result.put("message", "統計資料獲取成功");
            result.put("data", data);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "獲取統計資料失敗: " + e.getMessage());
        }
        
        return result;
    }

    /**
     * 記錄報修歷史
     */
    private void saveRepairHistory(Long repairId, String status, String changedBy, String note) {
        try {
            RepairHistory history = RepairHistory.builder()
                .repairId(repairId)
                .status(status)
                .changedBy(changedBy)
                .note(note)
                .build();
            
            repairHistoryRepository.save(history);
        } catch (Exception e) {
            // 記錄歷史失敗不應影響主要操作
            System.err.println("Failed to save repair history: " + e.getMessage());
        }
    }

    /**
     * 將Repair實體轉換為Map格式
     */
    private Map<String, Object> convertRepairToMap(Repair repair, boolean includeHistory) {
        Map<String, Object> repairMap = new HashMap<>();
        repairMap.put("id", repair.getRepairId());
        repairMap.put("category", repair.getCategory());
        repairMap.put("location", repair.getLocation());
        repairMap.put("description", repair.getDescription());
        repairMap.put("contactInfo", repair.getContactInfo());
        repairMap.put("status", repair.getStatus().name());
        repairMap.put("createdAt", repair.getCreatedAt() != null ? repair.getCreatedAt().format(formatter) : null);
        repairMap.put("updatedAt", repair.getUpdatedAt() != null ? repair.getUpdatedAt().format(formatter) : null);
        repairMap.put("createdBy", repair.getCreatedBy());
        repairMap.put("assignedTo", repair.getAssignedTo());
        repairMap.put("images", repair.getImages());
        repairMap.put("priority", repair.getPriority() != null ? repair.getPriority().name() : "NORMAL");
        repairMap.put("estimatedCompletion", 
            repair.getEstimatedCompletion() != null ? repair.getEstimatedCompletion().format(formatter) : null);
        repairMap.put("actualCompletion", 
            repair.getActualCompletion() != null ? repair.getActualCompletion().format(formatter) : null);
        repairMap.put("notes", repair.getNotes());
        
        if (includeHistory) {
            List<RepairHistory> historyList = repairHistoryRepository.findByRepairIdOrderByChangedAtDesc(repair.getRepairId());
            List<Map<String, Object>> history = historyList.stream()
                .map(h -> {
                    Map<String, Object> historyMap = new HashMap<>();
                    historyMap.put("status", h.getStatus());
                    historyMap.put("changedAt", h.getChangedAt().format(formatter));
                    historyMap.put("changedBy", h.getChangedBy());
                    historyMap.put("note", h.getNote());
                    return historyMap;
                })
                .collect(Collectors.toList());
            repairMap.put("history", history);
        }
        
        return repairMap;
    }
}
