package com.example.lhubackend.service.impl;

import com.example.lhubackend.dto.request.MarketItemRequest;
import com.example.lhubackend.dto.request.QueryMarketItemRequest;
import com.example.lhubackend.dto.request.UpdateMarketItemStatusRequest;
import com.example.lhubackend.dto.response.MarketItemResponse;
import com.example.lhubackend.dto.response.QueryMarketItemResponse;
import com.example.lhubackend.entity.MarketItem;
import com.example.lhubackend.entity.SysUser;
import com.example.lhubackend.enums.ItemCategory;
import com.example.lhubackend.enums.ItemStatus;
import com.example.lhubackend.enums.ItemType;
import com.example.lhubackend.exception.BusinessException;
import com.example.lhubackend.repository.MarketItemRepository;
import com.example.lhubackend.repository.SysUserRepository;
import com.example.lhubackend.repository.UserRepository;
import com.example.lhubackend.service.FileService;
import com.example.lhubackend.service.MarketItemService;
import com.example.lhubackend.util.SnowflakeIdGenerator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 商品服務實現類
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MarketItemServiceImpl implements MarketItemService {

    private final MarketItemRepository marketItemRepository;
    private final SysUserRepository sysUserRepository;
    private final UserRepository userRepository;
    private final FileService fileService;
    private final SnowflakeIdGenerator idGenerator;

    // 商品默認上架天數
    private static final int DEFAULT_LISTING_DAYS = 14;

    @Override
    @Transactional
    public MarketItem createMarketItem(MarketItemRequest request, MultipartFile file) {
        log.info("開始創建商品，商品名稱：{}", request.getItemName());

        // 驗證請求參數
        validateMarketItemRequest(request, file);

    // 查詢或自動建立對應的 SysUser（以學號為帳號）
    SysUser user = getOrCreateSysUserByAccount(request.getUserAccount());

        // 創建商品實體
        MarketItem marketItem = buildMarketItem(request, user);

        // 處理圖片上傳
        if (shouldUploadImage(request, file)) {
            String imageName = fileService.uploadFile(file);
            marketItem.setItemImage(imageName);
        }

        // 保存商品
        MarketItem savedItem = marketItemRepository.save(marketItem);
        log.info("商品創建成功，商品ID：{}", savedItem.getItemId());

        return savedItem;
    }

    /**
     * 依據 userAccount（通常為學號）取得 SysUser，若不存在則嘗試從 users 表自動建立一筆對應資料。
     */
    private SysUser getOrCreateSysUserByAccount(String userAccount) {
        if (!org.springframework.util.StringUtils.hasText(userAccount)) {
            throw new BusinessException("使用者帳號不能為空");
        }

        return sysUserRepository.findByUserAccount(userAccount).orElseGet(() -> {
            // 從 users 表尋找學生（studentId）
            return userRepository.findByStudentId(userAccount).map(u -> {
                SysUser su = new SysUser();
                su.setUserId(idGenerator.nextId());
                su.setUserAccount(u.getStudentId());
                su.setUserName(u.getUsername());
                su.setNickName(u.getUsername());
                su.setEmail(u.getEmail());
                su.setUserStatus((byte) 0); // 正常
                su.setCreateBy("SYSTEM");
                su.setUpdateBy("SYSTEM");
                // createTime/updateTime 由 @PrePersist 設定
                return sysUserRepository.save(su);
            }).orElseThrow(() -> new BusinessException("查無該使用者帳號"));
        });
    }

    @Override
    @Transactional
    public MarketItem updateMarketItem(MarketItemRequest request, MultipartFile file) {
        log.info("開始更新商品，商品ID：{}", request.getItemId());

        // 查詢現有商品
        MarketItem existingItem = getMarketItemById(request.getItemId());

        // 驗證商品狀態是否可更新
        validateItemStatusForUpdate(existingItem, request);

        // 更新商品信息
        updateItemFields(existingItem, request);

        // 處理圖片更新
        if (file != null && !file.isEmpty()) {
            updateItemImage(existingItem.getItemId(), file);
        }

        // 更新修改時間和修改者
        updateModificationInfo(existingItem, request);

        MarketItem savedItem = marketItemRepository.save(existingItem);
        log.info("商品更新成功，商品ID：{}", savedItem.getItemId());

        return savedItem;
    }

    @Override
    public String updateItemImage(Long itemId, MultipartFile file) {
        log.info("開始更新商品圖片，商品ID：{}", itemId);

        if (file == null || file.isEmpty()) {
            throw new BusinessException("圖片文件不能為空");
        }

        // 上傳新圖片
        String newImageName = fileService.uploadFile(file);

        if (itemId != null) {
            // 查詢商品並更新圖片
            MarketItem marketItem = getMarketItemById(itemId);
            String oldImageName = marketItem.getItemImage();

            // 刪除舊圖片
            if (StringUtils.hasText(oldImageName) && !oldImageName.equals(newImageName)) {
                try {
                    fileService.deleteFile(oldImageName);
                } catch (Exception e) {
                    log.warn("刪除舊圖片失敗：{}", oldImageName, e);
                }
            }

            // 更新商品圖片
            marketItem.setItemImage(newImageName);
            marketItemRepository.save(marketItem);
            log.info("商品圖片更新成功，商品ID：{}，新圖片：{}", itemId, newImageName);
        }

        return newImageName;
    }

    @Override
    public MarketItem getMarketItemById(Long itemId) {
        return marketItemRepository.findById(itemId)
                .orElseThrow(() -> new BusinessException("查無該商品，ID：" + itemId));
    }

    @Override
    public List<MarketItemResponse> getItemList(MarketItemRequest request) {
        log.info("開始查詢商品列表");

        // 建立查詢條件
        Specification<MarketItem> specification = buildItemListSpecification(request);

        // 建立分頁和排序
        Pageable pageable = buildPageable(request);

        // 執行查詢
        Page<MarketItem> itemPage = marketItemRepository.findAll(specification, pageable);

        // 轉換為響應DTO
        List<MarketItemResponse> responses = convertToMarketItemResponses(itemPage);

        // 應用排序條件
        applySortCondition(responses, request.getSortCondition());

        log.info("商品列表查詢完成，共找到 {} 筆記錄", responses.size());
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> queryMarketItem(QueryMarketItemRequest request) {
        log.info("開始後台查詢商品");

        // 建立分頁
        Pageable pageable = PageRequest.of(
                request.getPageNum() - 1, 
                request.getPageSize()
        );

        // 建立查詢條件
        Specification<MarketItem> specification = buildAdminQuerySpecification(request);

        // 執行查詢
        Page<MarketItem> itemPage = marketItemRepository.findAll(specification, pageable);

        // 轉換為響應DTO
        List<QueryMarketItemResponse> responses = convertToQueryMarketItemResponses(itemPage.getContent());

        // 建立結果Map
        Map<String, Object> result = new HashMap<>();
        result.put("total", itemPage.getTotalElements());
        result.put("pages", itemPage.getTotalPages());
        result.put("records", responses);

        log.info("後台商品查詢完成，共找到 {} 筆記錄", itemPage.getTotalElements());
        return result;
    }

    @Override
    @Transactional
    public QueryMarketItemResponse updateMarketItemStatus(UpdateMarketItemStatusRequest request) {
        log.info("開始更新商品狀態，商品ID：{}，新狀態：{}", request.getItemId(), request.getStatus());

        // 查詢商品
        MarketItem marketItem = getMarketItemById(request.getItemId());

        // 驗證商品是否在上架期間
        validateItemInListingPeriod(marketItem);

        // 更新商品狀態
        byte newStatus = ItemStatus.getValueFromDescription(request.getStatus());
        marketItem.setItemStatus(newStatus);
        marketItem.setUpdator(request.getUpdateBy());

        MarketItem savedItem = marketItemRepository.save(marketItem);

        // 轉換為響應DTO
        QueryMarketItemResponse response = convertToQueryMarketItemResponse(savedItem);

        log.info("商品狀態更新成功，商品ID：{}", savedItem.getItemId());
        return response;
    }

    @Override
    @Transactional
    public void deleteMarketItem(Long itemId) {
        log.info("開始刪除商品，商品ID：{}", itemId);

        MarketItem marketItem = getMarketItemById(itemId);

        // 刪除關聯的圖片文件
        if (StringUtils.hasText(marketItem.getItemImage())) {
            try {
                fileService.deleteFile(marketItem.getItemImage());
            } catch (Exception e) {
                log.warn("刪除商品圖片失敗：{}", marketItem.getItemImage(), e);
            }
        }

        marketItemRepository.delete(marketItem);
        log.info("商品刪除成功，商品ID：{}", itemId);
    }

    @Override
    @Transactional
    public void updateExpiredItemsStatus() {
        log.info("開始更新過期商品狀態");

        LocalDateTime now = LocalDateTime.now();
        List<MarketItem> expiredItems = marketItemRepository.findExpiredItemsByStatus(
                ItemStatus.ON_AUCTION.getValue(), now);

        if (!expiredItems.isEmpty()) {
            expiredItems.forEach(item -> {
                item.setItemStatus(ItemStatus.ITEM_REMOVED.getValue());
                item.setUpdator("SYSTEM");
            });

            marketItemRepository.saveAll(expiredItems);
            log.info("更新了 {} 筆過期商品狀態", expiredItems.size());
        } else {
            log.info("沒有需要更新的過期商品");
        }
    }

    @Override
    public Map<String, Object> getItemStatistics() {
        log.info("開始統計商品數據");

        Map<String, Object> statistics = new HashMap<>();

        // 統計各狀態商品數量
        List<Object[]> statusCounts = marketItemRepository.countByStatus();
        Map<String, Long> statusStatistics = statusCounts.stream()
                .collect(Collectors.toMap(
                        row -> ItemStatus.getDescriptionFromValue((Byte) row[0]),
                        row -> (Long) row[1]
                ));

        // 統計各分類商品數量
        List<Object[]> categoryCounts = marketItemRepository.countByCategory();
        Map<String, Long> categoryStatistics = categoryCounts.stream()
                .collect(Collectors.toMap(
                        row -> ItemCategory.getDescriptionFromValue((Byte) row[0]),
                        row -> (Long) row[1]
                ));

        // 總數統計
        long totalItems = marketItemRepository.count();
        
        // 特定狀態統計（方便前端直接使用）
        long onAuction = statusStatistics.getOrDefault("拍賣中", 0L);
        long completed = statusStatistics.getOrDefault("交易完成", 0L);
        long cancelled = statusStatistics.getOrDefault("交易取消", 0L);
        long removed = statusStatistics.getOrDefault("商品下架", 0L);
        
        // 統計今日新增商品
        java.time.LocalDate today = java.time.LocalDate.now();
        long todayItems = marketItemRepository.findAll().stream()
                .filter(item -> item.getItemStartDate() != null)
                .filter(item -> item.getItemStartDate().toLocalDate().equals(today))
                .count();
        
        // 統計近7天新增商品
        java.time.LocalDate sevenDaysAgo = today.minusDays(7);
        long recentItems = marketItemRepository.findAll().stream()
                .filter(item -> item.getItemStartDate() != null)
                .filter(item -> !item.getItemStartDate().toLocalDate().isBefore(sevenDaysAgo))
                .count();

        statistics.put("totalItems", totalItems);
        statistics.put("onAuction", onAuction);
        statistics.put("completed", completed);
        statistics.put("cancelled", cancelled);
        statistics.put("removed", removed);
        statistics.put("todayItems", todayItems);
        statistics.put("recentSevenDaysItems", recentItems);
        statistics.put("statusStatistics", statusStatistics);
        statistics.put("categoryStatistics", categoryStatistics);

        log.info("商品統計完成 - 總數: {}, 拍賣中: {}, 完成: {}, 下架: {}", 
                 totalItems, onAuction, completed, removed);
        return statistics;
    }

    @Override
    public String convertImageToBase64(String imagePath) {
        return fileService.convertFileToBase64(imagePath);
    }

    @Override
    public String saveBase64AsImage(String base64Data, String fileName) {
        return fileService.saveBase64AsFile(base64Data, fileName);
    }

    // ========== 私有輔助方法 ==========

    private void validateMarketItemRequest(MarketItemRequest request, MultipartFile file) {
        if (request == null) {
            throw new BusinessException("請求不能為空");
        }
        if (!StringUtils.hasText(request.getUserAccount())) {
            throw new BusinessException("使用者帳號不能為空");
        }
        if (!StringUtils.hasText(request.getItemType())) {
            throw new BusinessException("交易類型不能為空");
        }
        if (!StringUtils.hasText(request.getItemCategory())) {
            throw new BusinessException("商品分類不能為空");
        }
        if (request.getItemPrice() == null || request.getItemPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("商品價格必須大於0");
        }
        if (!StringUtils.hasText(request.getItemInfo())) {
            throw new BusinessException("商品資訊不能為空");
        }

        // 驗證賣東西時必須提供圖片
        if ("賣東西".equals(request.getItemType()) && (file == null || file.isEmpty()) && !StringUtils.hasText(request.getBase64Image())) {
            throw new BusinessException("賣東西時商品圖片不能為空");
        }
    }

    private MarketItem buildMarketItem(MarketItemRequest request, SysUser user) {
        MarketItem marketItem = new MarketItem();
        
        marketItem.setItemPrincipal(user.getUserId());
        marketItem.setItemName(request.getItemName());
        marketItem.setItemType(ItemType.getValueFromDescription(request.getItemType()));
        marketItem.setItemStatus(ItemStatus.ON_AUCTION.getValue());
        marketItem.setItemCategory(ItemCategory.getValueFromDescription(request.getItemCategory()));
        marketItem.setItemPrice(request.getItemPrice());
        marketItem.setItemInfo(request.getItemInfo());
        marketItem.setUpdator(user.getUserName());

        LocalDateTime now = LocalDateTime.now();
        marketItem.setItemStartDate(now);
        marketItem.setItemEndDate(now.plusDays(DEFAULT_LISTING_DAYS));

        return marketItem;
    }

    private boolean shouldUploadImage(MarketItemRequest request, MultipartFile file) {
        // 賣東西類型必須上傳圖片
        if ("賣東西".equals(request.getItemType())) {
            return true;
        }
        // 買東西類型如果提供了圖片也可以上傳
        return "買東西".equals(request.getItemType()) && file != null && !file.isEmpty();
    }

    private void validateItemStatusForUpdate(MarketItem existingItem, MarketItemRequest request) {
        if (request.getItemStatus() != null) {
            String newStatus = request.getItemStatus();
            byte currentStatus = existingItem.getItemStatus();

            // 只有拍賣中的商品才能變更為交易完成或交易取消
            if (currentStatus == ItemStatus.ON_AUCTION.getValue()) {
                if (!"交易完成".equals(newStatus) && !"交易取消".equals(newStatus)) {
                    throw new BusinessException("只能將拍賣中的商品狀態更改為交易完成或交易取消");
                }
            } else {
                throw new BusinessException("只有拍賣中的商品才能變更狀態");
            }
        }
    }

    private void updateItemFields(MarketItem existingItem, MarketItemRequest request) {
        if (StringUtils.hasText(request.getItemName())) {
            existingItem.setItemName(request.getItemName());
        }
        if (request.getItemPrice() != null) {
            existingItem.setItemPrice(request.getItemPrice());
        }
        if (StringUtils.hasText(request.getItemCategory())) {
            existingItem.setItemCategory(ItemCategory.getValueFromDescription(request.getItemCategory()));
        }
        if (StringUtils.hasText(request.getItemInfo())) {
            existingItem.setItemInfo(request.getItemInfo());
        }
        if (StringUtils.hasText(request.getItemStatus())) {
            existingItem.setItemStatus(ItemStatus.getValueFromDescription(request.getItemStatus()));
        }
    }

    private void updateModificationInfo(MarketItem existingItem, MarketItemRequest request) {
        existingItem.setUpdateTime(LocalDateTime.now());
        
        if (StringUtils.hasText(request.getUserAccount())) {
            sysUserRepository.findByUserAccount(request.getUserAccount())
                    .ifPresent(user -> existingItem.setUpdator(user.getUserName()));
        }
    }

    private Specification<MarketItem> buildItemListSpecification(MarketItemRequest request) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 必要條件：商品狀態不是已下架
            predicates.add(criteriaBuilder.notEqual(root.get("itemStatus"), ItemStatus.ITEM_REMOVED.getValue()));

            // 必要條件：商品未過期
            LocalDateTime currentDate = LocalDateTime.now();
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("itemEndDate"), currentDate));

            // 按用戶帳號篩選
            if (StringUtils.hasText(request.getUserAccount())) {
                SysUser user = sysUserRepository.findByUserAccount(request.getUserAccount())
                        .orElseThrow(() -> new BusinessException("查無該使用者帳號"));
                predicates.add(criteriaBuilder.equal(root.get("itemPrincipal"), user.getUserId()));
            }

            // 關鍵字搜尋
            if (StringUtils.hasText(request.getKeyword())) {
                predicates.add(criteriaBuilder.like(root.get("itemName"), "%" + request.getKeyword() + "%"));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Specification<MarketItem> buildAdminQuerySpecification(QueryMarketItemRequest request) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 按商品ID篩選
            if (request.getItemId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("itemId"), request.getItemId()));
            }

            // 按商品名稱模糊查詢
            if (StringUtils.hasText(request.getItemName())) {
                predicates.add(criteriaBuilder.like(root.get("itemName"), "%" + request.getItemName() + "%"));
            }

            // 按交易類型篩選
            if (StringUtils.hasText(request.getItemType())) {
                byte itemType = ItemType.getValueFromDescription(request.getItemType());
                predicates.add(criteriaBuilder.equal(root.get("itemType"), itemType));
            }

            // 按交易狀態篩選
            if (StringUtils.hasText(request.getItemStatus())) {
                try {
                    // 處理前端傳來的英文狀態值
                    byte itemStatus;
                    switch (request.getItemStatus().toUpperCase()) {
                        case "AVAILABLE":
                            itemStatus = ItemStatus.ON_AUCTION.getValue();
                            break;
                        case "SOLD":
                            itemStatus = ItemStatus.TRANSACTION_COMPLETED.getValue();
                            break;
                        case "INACTIVE":
                            itemStatus = ItemStatus.ITEM_REMOVED.getValue();
                            break;
                        default:
                            // 嘗試通過中文描述查找
                            itemStatus = ItemStatus.getValueFromDescription(request.getItemStatus());
                            break;
                    }
                    predicates.add(criteriaBuilder.equal(root.get("itemStatus"), itemStatus));
                } catch (IllegalArgumentException e) {
                    log.warn("無效的商品狀態: {}", request.getItemStatus());
                    // 如果狀態無效，添加一個永遠為false的條件
                    predicates.add(criteriaBuilder.equal(criteriaBuilder.literal(1), 0));
                }
            }

            // 按商品分類篩選
            if (StringUtils.hasText(request.getItemCategory())) {
                try {
                    // 處理前端傳來的中文類別名稱
                    byte itemCategory;
                    switch (request.getItemCategory()) {
                        case "電子產品":
                            itemCategory = ItemCategory.DIGITAL_INFORMATION.getValue();
                            break;
                        case "書籍":
                            itemCategory = ItemCategory.BOOKS_AND_TOYS.getValue();
                            break;
                        case "生活用品":
                            itemCategory = ItemCategory.HOME_APPLIANCES.getValue();
                            break;
                        case "運動用品":
                        case "其他":
                            itemCategory = ItemCategory.OTHERS.getValue();
                            break;
                        default:
                            // 嘗試通過中文描述查找
                            itemCategory = ItemCategory.getValueFromDescription(request.getItemCategory());
                            break;
                    }
                    predicates.add(criteriaBuilder.equal(root.get("itemCategory"), itemCategory));
                } catch (IllegalArgumentException e) {
                    log.warn("無效的商品類別: {}", request.getItemCategory());
                    // 如果類別無效，添加一個永遠為false的條件
                    predicates.add(criteriaBuilder.equal(criteriaBuilder.literal(1), 0));
                }
            }

            // 按委託人名稱篩選
            if (StringUtils.hasText(request.getItemPrincipalName())) {
                List<SysUser> users = sysUserRepository.findByUserNameOrNickNameContaining(request.getItemPrincipalName());
                if (!users.isEmpty()) {
                    List<Long> userIds = users.stream().map(SysUser::getUserId).collect(Collectors.toList());
                    predicates.add(root.get("itemPrincipal").in(userIds));
                } else {
                    // 如果沒找到對應用戶，添加一個永遠為false的條件
                    predicates.add(criteriaBuilder.equal(criteriaBuilder.literal(1), 0));
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Pageable buildPageable(MarketItemRequest request) {
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 10;
        
        // 默認按創建時間降序排序
        Sort sort = Sort.by(Sort.Direction.DESC, "createTime");
        
        return PageRequest.of(page, size, sort);
    }

    private List<MarketItemResponse> convertToMarketItemResponses(Page<MarketItem> itemPage) {
        List<MarketItem> items = itemPage.getContent();
        
        // 收集所有委託人ID
        Set<Long> principalIds = items.stream()
                .map(MarketItem::getItemPrincipal)
                .collect(Collectors.toSet());

        // 批量查詢用戶信息
        Map<Long, SysUser> userMap = sysUserRepository.findAllById(principalIds)
                .stream()
                .collect(Collectors.toMap(SysUser::getUserId, user -> user));

        // 轉換為響應DTO
        return items.stream()
                .map(item -> convertToMarketItemResponse(item, userMap.get(item.getItemPrincipal()), itemPage.getTotalPages()))
                .collect(Collectors.toList());
    }

    private MarketItemResponse convertToMarketItemResponse(MarketItem item, SysUser principal, int totalPages) {
        MarketItemResponse response = new MarketItemResponse();
        
        response.setItemId(String.valueOf(item.getItemId()));
        response.setItemName(item.getItemName());
        response.setItemType(ItemType.getDescriptionFromValue(item.getItemType()));
        response.setItemStatus(ItemStatus.getDescriptionFromValue(item.getItemStatus()));
        response.setItemCategory(ItemCategory.getDescriptionFromValue(item.getItemCategory()));
        response.setItemPrice(item.getItemPrice());
        response.setItemInfo(item.getItemInfo());
        response.setPages(totalPages);

        // 設置委託人信息
        if (principal != null) {
            response.setPrincipal(principal.getNickName() != null ? principal.getNickName() : principal.getUserName());
        }

        // 設置日期和剩餘天數
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        response.setItemStartDate(item.getItemStartDate().format(formatter));
        response.setItemEndDate(item.getItemEndDate().format(formatter));
        
        long daysRemaining = ChronoUnit.DAYS.between(LocalDateTime.now(), item.getItemEndDate());
        response.setDaysRemaining(Math.max(0, daysRemaining));

        // 設置圖片URL或Base64
        if (StringUtils.hasText(item.getItemImage())) {
            try {
                String imageUrl = fileService.getFileUrl(item.getItemImage());
                response.setItemImage(imageUrl);
            } catch (Exception e) {
                log.warn("獲取圖片URL失敗：{}", item.getItemImage(), e);
                response.setItemImage(null);
            }
        }

        return response;
    }

    private List<QueryMarketItemResponse> convertToQueryMarketItemResponses(List<MarketItem> items) {
        return items.stream()
                .map(this::convertToQueryMarketItemResponse)
                .collect(Collectors.toList());
    }

    private QueryMarketItemResponse convertToQueryMarketItemResponse(MarketItem item) {
        QueryMarketItemResponse response = new QueryMarketItemResponse();
        
        // 基本商品信息
        response.setItemId(String.valueOf(item.getItemId()));
        response.setItemName(item.getItemName());
        response.setItemType(ItemType.getDescriptionFromValue(item.getItemType()));
        response.setItemStatus(ItemStatus.getDescriptionFromValue(item.getItemStatus()));
        response.setItemCategory(ItemCategory.getDescriptionFromValue(item.getItemCategory()));
        response.setItemPrice(item.getItemPrice());
        response.setItemInfo(item.getItemInfo());
        response.setUpdator(item.getUpdator());

        // 設置日期
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        response.setItemStartDate(item.getItemStartDate().format(formatter));
        response.setItemEndDate(item.getItemEndDate().format(formatter));
        if (item.getUpdateTime() != null) {
            response.setUpdateTime(item.getUpdateTime().format(formatter));
        }

        // 設置委託人信息
        sysUserRepository.findById(item.getItemPrincipal()).ifPresent(user -> {
            response.setUserId(String.valueOf(user.getUserId()));
            response.setUserName(user.getUserName());
            response.setUserNickname(user.getNickName());
            response.setUserAccount(user.getUserAccount());
        });

        // 設置圖片
        if (StringUtils.hasText(item.getItemImage())) {
            try {
                String imageUrl = fileService.getFileUrl(item.getItemImage());
                response.setItemImage(imageUrl);
            } catch (Exception e) {
                log.warn("獲取圖片URL失敗：{}", item.getItemImage(), e);
                response.setItemImage(null);
            }
        }

        return response;
    }

    private void applySortCondition(List<MarketItemResponse> responses, String sortCondition) {
        if (StringUtils.hasText(sortCondition)) {
            if ("daysRemaining".equals(sortCondition)) {
                responses.sort(Comparator.comparing(MarketItemResponse::getDaysRemaining).reversed());
            } else if ("createTime".equals(sortCondition)) {
                responses.sort(Comparator.comparing(MarketItemResponse::getItemStartDate));
            }
        }
    }

    private void validateItemInListingPeriod(MarketItem marketItem) {
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(marketItem.getItemEndDate().plusDays(1))) {
            throw new BusinessException("商品不在上架期間，無法更新商品狀態");
        }
    }
}
