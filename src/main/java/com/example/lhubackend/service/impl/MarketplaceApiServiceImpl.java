package com.example.lhubackend.service.impl;

import com.example.lhubackend.entity.MarketItem;
import com.example.lhubackend.entity.User;
import com.example.lhubackend.enums.ItemCategory;
import com.example.lhubackend.enums.ItemStatus;
import com.example.lhubackend.exception.BusinessException;
import com.example.lhubackend.repository.MarketItemRepository;
import com.example.lhubackend.repository.UserRepository;
import com.example.lhubackend.service.FileService;
import com.example.lhubackend.service.MarketplaceApiService;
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
import java.util.*;
import java.util.stream.Collectors;

/**
 * 二手市集管理系統API服務實現類
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MarketplaceApiServiceImpl implements MarketplaceApiService {

    private final MarketItemRepository marketItemRepository;
    private final UserRepository userRepository;
    private final FileService fileService;
    private final SnowflakeIdGenerator idGenerator;

    // 商品默認上架天數
    private static final int DEFAULT_LISTING_DAYS = 14;

    @Override
    @Transactional
    public Map<String, Object> createItem(String title, String description, String price, 
                                          String category, String condition, MultipartFile[] images,
                                          String contactPhone, String location, String tags, Long userId) {
        
        log.info("開始創建商品，商品標題：{}，創建者ID：{}", title, userId);
        
        // 驗證用戶
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用戶不存在"));

        // 創建商品實體
        MarketItem marketItem = new MarketItem();
        marketItem.setItemId(idGenerator.nextId());
        marketItem.setItemPrincipal(userId);
        marketItem.setItemName(title);
        marketItem.setItemType((byte) 1); // 預設為賣東西
        marketItem.setItemStatus(ItemStatus.ON_AUCTION.getValue());
        
        // 處理類別映射（API規格到內部枚舉的映射）
        marketItem.setItemCategory(mapCategoryToEnum(category));
        
        marketItem.setItemPrice(new BigDecimal(price));
        marketItem.setItemInfo(description);
        
        LocalDateTime now = LocalDateTime.now();
        marketItem.setItemStartDate(now);
        marketItem.setItemEndDate(now.plusDays(DEFAULT_LISTING_DAYS));
        marketItem.setUpdator(user.getUsername());

        // 處理圖片上傳
        if (images != null && images.length > 0) {
            try {
                String imageName = fileService.uploadFile(images[0]); // 暫時只處理第一張圖片
                marketItem.setItemImage(imageName);
            } catch (Exception e) {
                log.error("圖片上傳失敗", e);
                // 可以選擇拋出異常或繼續創建商品（無圖片）
            }
        }

        // 保存商品
        MarketItem savedItem = marketItemRepository.save(marketItem);
        log.info("商品創建成功，商品ID：{}", savedItem.getItemId());

        // 構建返回數據
        return buildItemResponse(savedItem, user);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getItemList(int page, int size, String category, String condition,
                                           String priceMin, String priceMax, String sort, String direction) {
        
        log.info("查詢商品列表，頁碼：{}，每頁：{}", page, size);
        
        // 構建分頁和排序
        Pageable pageable = buildPageable(page, size, sort, direction);
        
        // 構建查詢條件
        Specification<MarketItem> spec = buildSpecification(category, condition, priceMin, priceMax, null);
        
        // 執行查詢
        Page<MarketItem> itemPage = marketItemRepository.findAll(spec, pageable);
        
        // 構建返回數據
        List<Map<String, Object>> content = itemPage.getContent().stream()
                .map(this::buildItemListResponse)
                .collect(Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("content", content);
        result.put("totalElements", itemPage.getTotalElements());
        result.put("totalPages", itemPage.getTotalPages());
        result.put("number", itemPage.getNumber());
        result.put("size", itemPage.getSize());
        
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getItemDetails(Long id) {
        log.info("查詢商品詳情，商品ID：{}", id);
        
        MarketItem item = marketItemRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        
        // 增加瀏覽次數的邏輯可以在這裡添加
        // updateViewCount(id);
        
        User user = userRepository.findById(item.getItemPrincipal()).orElse(null);
        
        return buildItemDetailResponse(item, user);
    }

    @Override
    @Transactional
    public Map<String, Object> updateItem(Long id, String title, String description, String price,
                                          String category, String condition, MultipartFile[] images,
                                          String contactPhone, String location, String tags, 
                                          Long userId, String role) {
        
        log.info("更新商品，商品ID：{}，操作者ID：{}", id, userId);
        
        MarketItem item = marketItemRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        
        // 權限檢查：只有商品創建者或管理員可以修改
        if (!item.getItemPrincipal().equals(userId) && !"ADMIN".equals(role)) {
            throw new BusinessException("無權限修改此商品");
        }
        
        // 更新商品資訊
        if (StringUtils.hasText(title)) {
            item.setItemName(title);
        }
        if (StringUtils.hasText(description)) {
            item.setItemInfo(description);
        }
        if (StringUtils.hasText(price)) {
            item.setItemPrice(new BigDecimal(price));
        }
        if (StringUtils.hasText(category)) {
            item.setItemCategory(mapCategoryToEnum(category));
        }
        
        // 處理圖片更新
        if (images != null && images.length > 0) {
            try {
                String imageName = fileService.uploadFile(images[0]);
                item.setItemImage(imageName);
            } catch (Exception e) {
                log.error("圖片上傳失敗", e);
            }
        }
        
        item.setUpdateTime(LocalDateTime.now());
        MarketItem updatedItem = marketItemRepository.save(item);
        
        User user = userRepository.findById(item.getItemPrincipal()).orElse(null);
        return buildItemResponse(updatedItem, user);
    }

    @Override
    @Transactional
    public Map<String, Object> deleteItem(Long id, Long userId, String role) {
        log.info("刪除商品，商品ID：{}，操作者ID：{}", id, userId);
        
        MarketItem item = marketItemRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        
        // 權限檢查：只有商品創建者或管理員可以刪除
        if (!item.getItemPrincipal().equals(userId) && !"ADMIN".equals(role)) {
            throw new BusinessException("無權限刪除此商品");
        }
        
        // 軟刪除：將狀態設為已下架
        item.setItemStatus(ItemStatus.ITEM_REMOVED.getValue());
        item.setUpdateTime(LocalDateTime.now());
        marketItemRepository.save(item);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("deletedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getItemsByCategory(String category, int page, int size, String condition,
                                                  String priceMin, String priceMax, String sort, String direction) {
        
        log.info("按類別查詢商品，類別：{}", category);
        
        // 構建分頁和排序
        Pageable pageable = buildPageable(page, size, sort, direction);
        
        // 構建查詢條件（包含類別）
        Specification<MarketItem> spec = buildSpecification(category, condition, priceMin, priceMax, null);
        
        // 執行查詢
        Page<MarketItem> itemPage = marketItemRepository.findAll(spec, pageable);
        
        // 構建返回數據
        List<Map<String, Object>> content = itemPage.getContent().stream()
                .map(this::buildItemListResponse)
                .collect(Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("content", content);
        result.put("totalElements", itemPage.getTotalElements());
        result.put("totalPages", itemPage.getTotalPages());
        result.put("number", itemPage.getNumber());
        result.put("size", itemPage.getSize());
        
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> searchItems(String keyword, int page, int size, String category,
                                           String condition, String priceMin, String priceMax) {
        
        log.info("搜尋商品，關鍵字：{}", keyword);
        
        // 構建分頁
        Pageable pageable = buildPageable(page, size, "createdAt", "desc");
        
        // 構建搜尋條件
        Specification<MarketItem> spec = buildSpecification(category, condition, priceMin, priceMax, keyword);
        
        // 執行查詢
        Page<MarketItem> itemPage = marketItemRepository.findAll(spec, pageable);
        
        // 構建返回數據
        List<Map<String, Object>> content = itemPage.getContent().stream()
                .map(this::buildItemListResponse)
                .collect(Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("content", content);
        result.put("totalElements", itemPage.getTotalElements());
        result.put("totalPages", itemPage.getTotalPages());
        result.put("number", itemPage.getNumber());
        result.put("size", itemPage.getSize());
        
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getStatistics(String period, String userId) {
        log.info("獲取商品統計，期間：{}，用戶ID：{}", period, userId);
        
        LocalDateTime startTime = calculateStartTime(period);
        Long userIdLong = StringUtils.hasText(userId) ? Long.parseLong(userId) : null;
        
        // 基本統計
        Map<String, Object> statistics = new HashMap<>();
        
        // 總商品數
        long totalItems = getTotalItemsCount(userIdLong, startTime);
        statistics.put("totalItems", totalItems);
        
        // 活躍商品數
        long activeItems = getActiveItemsCount(userIdLong, startTime);
        statistics.put("activeItems", activeItems);
        
        // 已售出商品數
        long soldItems = getSoldItemsCount(userIdLong, startTime);
        statistics.put("soldItems", soldItems);
        
        // 總瀏覽次數（暫時返回0，需要實作瀏覽統計表）
        statistics.put("totalViews", 0L);
        
        // 平均價格
        double averagePrice = getAveragePrice(userIdLong, startTime);
        statistics.put("averagePrice", averagePrice);
        
        // 類別統計
        List<Map<String, Object>> categoryStats = getCategoryStatistics(userIdLong, startTime);
        statistics.put("categoryStats", categoryStats);
        
        // 狀況統計（這裡映射到狀態統計）
        List<Map<String, Object>> conditionStats = getStatusStatistics(userIdLong, startTime);
        statistics.put("conditionStats", conditionStats);
        
        // 最近商品
        List<Map<String, Object>> recentItems = getRecentItems(userIdLong, 5);
        statistics.put("recentItems", recentItems);
        
        // 熱門商品（暫時按創建時間排序，需要實作瀏覽統計）
        List<Map<String, Object>> popularItems = getPopularItems(userIdLong, 5);
        statistics.put("popularItems", popularItems);
        
        return statistics;
    }

    // =============== 私有輔助方法 ===============

    /**
     * 映射API類別到內部枚舉
     */
    private byte mapCategoryToEnum(String category) {
        return switch (category) {
            case "電子產品" -> ItemCategory.DIGITAL_INFORMATION.getValue();
            case "書籍教材" -> ItemCategory.BOOKS_AND_TOYS.getValue();
            case "服飾配件" -> ItemCategory.FASHION_AND_ACCESSORIES.getValue();
            case "運動用品" -> ItemCategory.OTHERS.getValue(); // 暫時映射到其他
            case "生活用品" -> ItemCategory.HOME_APPLIANCES.getValue();
            case "其他" -> ItemCategory.OTHERS.getValue();
            default -> ItemCategory.OTHERS.getValue();
        };
    }

    /**
     * 映射內部枚舉到API類別
     */
    private String mapEnumToCategory(byte categoryValue) {
        return switch (categoryValue) {
            case 1 -> "電子產品";
            case 4 -> "書籍教材";
            case 2 -> "服飾配件";
            case 3 -> "生活用品";
            case 5, 0 -> "其他";
            default -> "其他";
        };
    }

    /**
     * 構建分頁對象
     */
    private Pageable buildPageable(int page, int size, String sort, String direction) {
        Sort sortObj = Sort.by(Sort.Direction.fromString(direction.toUpperCase()), mapSortField(sort));
        return PageRequest.of(page, size, sortObj);
    }

    /**
     * 映射排序字段
     */
    private String mapSortField(String sort) {
        return switch (sort) {
            case "createdAt" -> "createTime";
            case "updatedAt" -> "updateTime";
            case "price" -> "itemPrice";
            case "title" -> "itemName";
            default -> "createTime";
        };
    }

    /**
     * 構建查詢條件
     */
    private Specification<MarketItem> buildSpecification(String category, String condition, 
                                                        String priceMin, String priceMax, String keyword) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 基本條件：未下架
            predicates.add(criteriaBuilder.notEqual(root.get("itemStatus"), ItemStatus.ITEM_REMOVED.getValue()));

            // 類別條件
            if (StringUtils.hasText(category)) {
                byte categoryValue = mapCategoryToEnum(category);
                predicates.add(criteriaBuilder.equal(root.get("itemCategory"), categoryValue));
            }

            // 價格範圍
            if (StringUtils.hasText(priceMin)) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("itemPrice"), new BigDecimal(priceMin)));
            }
            if (StringUtils.hasText(priceMax)) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("itemPrice"), new BigDecimal(priceMax)));
            }

            // 關鍵字搜尋
            if (StringUtils.hasText(keyword)) {
                Predicate titlePredicate = criteriaBuilder.like(root.get("itemName"), "%" + keyword + "%");
                Predicate descriptionPredicate = criteriaBuilder.like(root.get("itemInfo"), "%" + keyword + "%");
                predicates.add(criteriaBuilder.or(titlePredicate, descriptionPredicate));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * 構建商品回應
     */
    private Map<String, Object> buildItemResponse(MarketItem item, User user) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", item.getItemId());
        response.put("title", item.getItemName());
        response.put("description", item.getItemInfo());
        response.put("price", item.getItemPrice());
        response.put("category", mapEnumToCategory(item.getItemCategory()));
        response.put("condition", mapStatusToCondition(item.getItemStatus()));
        response.put("status", mapStatusToApiStatus(item.getItemStatus()));
        
        // 處理圖片
        List<String> images = new ArrayList<>();
        if (StringUtils.hasText(item.getItemImage())) {
            try {
                String imageUrl = fileService.getFileUrl(item.getItemImage());
                images.add(imageUrl);
            } catch (Exception e) {
                log.warn("獲取圖片URL失敗：{}", item.getItemImage(), e);
            }
        }
        response.put("images", images);
        
        response.put("contactPhone", ""); // 預留字段
        response.put("location", ""); // 預留字段
        response.put("tags", new ArrayList<>()); // 預留字段
        response.put("viewCount", 0); // 預留字段，需要實作瀏覽統計
        response.put("createdBy", user != null ? user.getUsername() : "");
        response.put("createdAt", item.getCreateTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        response.put("updatedAt", item.getUpdateTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        
        return response;
    }

    /**
     * 構建商品列表回應
     */
    private Map<String, Object> buildItemListResponse(MarketItem item) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", item.getItemId());
        response.put("title", item.getItemName());
        response.put("description", item.getItemInfo());
        response.put("price", item.getItemPrice());
        response.put("category", mapEnumToCategory(item.getItemCategory()));
        response.put("condition", mapStatusToCondition(item.getItemStatus()));
        response.put("status", mapStatusToApiStatus(item.getItemStatus()));
        
        // 主圖片
        String mainImage = "";
        if (StringUtils.hasText(item.getItemImage())) {
            try {
                mainImage = fileService.getFileUrl(item.getItemImage());
            } catch (Exception e) {
                log.warn("獲取圖片URL失敗：{}", item.getItemImage(), e);
            }
        }
        response.put("mainImage", mainImage);
        
        response.put("viewCount", 0); // 預留字段
        response.put("createdBy", ""); // 簡化版本不返回用戶信息
        response.put("userName", ""); // 預留字段
        response.put("createdAt", item.getCreateTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        response.put("updatedAt", item.getUpdateTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        
        return response;
    }

    /**
     * 構建商品詳情回應
     */
    private Map<String, Object> buildItemDetailResponse(MarketItem item, User user) {
        Map<String, Object> response = buildItemResponse(item, user);
        
        // 添加詳情特有字段
        if (user != null) {
            response.put("userName", user.getUsername());
            response.put("userAvatar", ""); // 預留字段
        }
        
        return response;
    }

    /**
     * 映射狀態到條件
     */
    private String mapStatusToCondition(byte status) {
        // 這裡簡化處理，實際應該有獨立的商品狀況字段
        return "良好";
    }

    /**
     * 映射狀態到API狀態
     */
    private String mapStatusToApiStatus(byte status) {
        return switch (status) {
            case 0 -> "ACTIVE";
            case 1 -> "SOLD";
            case 2 -> "RESERVED";
            case 3 -> "INACTIVE";
            default -> "ACTIVE";
        };
    }

    // =============== 統計相關私有方法 ===============

    private LocalDateTime calculateStartTime(String period) {
        if (!StringUtils.hasText(period)) {
            return LocalDateTime.now().minusYears(10); // 預設很久以前
        }
        
        return switch (period.toLowerCase()) {
            case "today" -> LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            case "week" -> LocalDateTime.now().minusWeeks(1);
            case "month" -> LocalDateTime.now().minusMonths(1);
            case "year" -> LocalDateTime.now().minusYears(1);
            default -> LocalDateTime.now().minusYears(10);
        };
    }

    private long getTotalItemsCount(Long userId, LocalDateTime startTime) {
        if (userId != null) {
            return marketItemRepository.count((root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.equal(root.get("itemPrincipal"), userId));
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createTime"), startTime));
                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            });
        } else {
            return marketItemRepository.count((root, query, criteriaBuilder) -> 
                criteriaBuilder.greaterThanOrEqualTo(root.get("createTime"), startTime));
        }
    }

    private long getActiveItemsCount(Long userId, LocalDateTime startTime) {
        return marketItemRepository.count((root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("itemStatus"), ItemStatus.ON_AUCTION.getValue()));
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createTime"), startTime));
            if (userId != null) {
                predicates.add(criteriaBuilder.equal(root.get("itemPrincipal"), userId));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        });
    }

    private long getSoldItemsCount(Long userId, LocalDateTime startTime) {
        return marketItemRepository.count((root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("itemStatus"), ItemStatus.TRANSACTION_COMPLETED.getValue()));
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createTime"), startTime));
            if (userId != null) {
                predicates.add(criteriaBuilder.equal(root.get("itemPrincipal"), userId));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        });
    }

    private double getAveragePrice(Long userId, LocalDateTime startTime) {
        // 簡化實現，實際可能需要使用原生查詢
        List<MarketItem> items;
        if (userId != null) {
            items = marketItemRepository.findAll((root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.equal(root.get("itemPrincipal"), userId));
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createTime"), startTime));
                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            });
        } else {
            items = marketItemRepository.findAll((root, query, criteriaBuilder) -> 
                criteriaBuilder.greaterThanOrEqualTo(root.get("createTime"), startTime));
        }
        
        return items.stream()
                .mapToDouble(item -> item.getItemPrice().doubleValue())
                .average()
                .orElse(0.0);
    }

    private List<Map<String, Object>> getCategoryStatistics(Long userId, LocalDateTime startTime) {
        // 簡化實現，實際應該使用GROUP BY查詢
        List<MarketItem> items;
        if (userId != null) {
            items = marketItemRepository.findAll((root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.equal(root.get("itemPrincipal"), userId));
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createTime"), startTime));
                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            });
        } else {
            items = marketItemRepository.findAll((root, query, criteriaBuilder) -> 
                criteriaBuilder.greaterThanOrEqualTo(root.get("createTime"), startTime));
        }

        Map<String, Long> categoryCount = items.stream()
                .collect(Collectors.groupingBy(
                    item -> mapEnumToCategory(item.getItemCategory()),
                    Collectors.counting()
                ));

        long total = items.size();
        return categoryCount.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> stat = new HashMap<>();
                    stat.put("category", entry.getKey());
                    stat.put("count", entry.getValue());
                    stat.put("percentage", total > 0 ? (entry.getValue() * 100.0 / total) : 0.0);
                    return stat;
                })
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> getStatusStatistics(Long userId, LocalDateTime startTime) {
        // 類似類別統計的實現
        List<MarketItem> items;
        if (userId != null) {
            items = marketItemRepository.findAll((root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.equal(root.get("itemPrincipal"), userId));
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createTime"), startTime));
                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            });
        } else {
            items = marketItemRepository.findAll((root, query, criteriaBuilder) -> 
                criteriaBuilder.greaterThanOrEqualTo(root.get("createTime"), startTime));
        }

        Map<String, Long> statusCount = items.stream()
                .collect(Collectors.groupingBy(
                    item -> ItemStatus.getDescriptionFromValue(item.getItemStatus()),
                    Collectors.counting()
                ));

        long total = items.size();
        return statusCount.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> stat = new HashMap<>();
                    stat.put("condition", entry.getKey());
                    stat.put("count", entry.getValue());
                    stat.put("percentage", total > 0 ? (entry.getValue() * 100.0 / total) : 0.0);
                    return stat;
                })
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> getRecentItems(Long userId, int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createTime"));
        
        Page<MarketItem> items;
        if (userId != null) {
            items = marketItemRepository.findAll((root, query, criteriaBuilder) -> 
                criteriaBuilder.equal(root.get("itemPrincipal"), userId), pageable);
        } else {
            items = marketItemRepository.findAll(pageable);
        }

        return items.getContent().stream()
                .map(item -> {
                    Map<String, Object> itemMap = new HashMap<>();
                    itemMap.put("id", item.getItemId());
                    itemMap.put("title", item.getItemName());
                    itemMap.put("price", item.getItemPrice());
                    itemMap.put("createdAt", item.getCreateTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                    return itemMap;
                })
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> getPopularItems(Long userId, int limit) {
        // 暫時按創建時間排序，實際應該按瀏覽次數排序
        return getRecentItems(userId, limit);
    }
}
