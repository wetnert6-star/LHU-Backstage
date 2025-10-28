package com.example.lhubackend.service.impl;

import com.example.lhubackend.dto.request.ItemContactRequest;
import com.example.lhubackend.dto.response.ItemContactResponse;
import com.example.lhubackend.entity.ItemContactRecord;
import com.example.lhubackend.entity.MarketItem;
import com.example.lhubackend.entity.SysUser;
import com.example.lhubackend.enums.ContactStatus;
import com.example.lhubackend.exception.BusinessException;
import com.example.lhubackend.repository.ItemContactRecordRepository;
import com.example.lhubackend.repository.MarketItemRepository;
import com.example.lhubackend.repository.SysUserRepository;
import com.example.lhubackend.service.ItemContactRecordService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 聯絡記錄服務實現類
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ItemContactRecordServiceImpl implements ItemContactRecordService {

    private final ItemContactRecordRepository contactRecordRepository;
    private final MarketItemRepository marketItemRepository;
    private final SysUserRepository sysUserRepository;

    @Override
    @Transactional
    public ItemContactRecord createContactRecord(ItemContactRequest request) {
        log.info("開始創建聯絡記錄，商品ID：{}，用戶：{}", request.getItemId(), request.getUserAccount());

        // 驗證請求參數
        validateContactRequest(request);

        // 查詢用戶信息
        SysUser user = sysUserRepository.findByUserAccount(request.getUserAccount())
                .orElseThrow(() -> new BusinessException("查無該使用者帳號"));

        // 查詢商品信息
        MarketItem marketItem = marketItemRepository.findById(request.getItemId())
                .orElseThrow(() -> new BusinessException("查無該商品"));

        // 檢查是否為商品擁有者
        if (marketItem.getItemPrincipal().equals(user.getUserId())) {
            throw new BusinessException("不能聯絡自己的商品");
        }

        // 檢查是否已存在聯絡記錄（去重邏輯）
        if (existsContactRecord(request.getItemId(), user.getUserId())) {
            throw new BusinessException("您已經聯絡過該商品了");
        }

        // 創建聯絡記錄
        ItemContactRecord contactRecord = buildContactRecord(request, user.getUserId());

        ItemContactRecord savedRecord = contactRecordRepository.save(contactRecord);
        log.info("聯絡記錄創建成功，記錄ID：{}", savedRecord.getRecordId());

        return savedRecord;
    }

    @Override
    public List<ItemContactResponse> getContactRecordsByItemId(Long itemId) {
        log.info("查詢商品聯絡記錄，商品ID：{}", itemId);

        List<ItemContactRecord> records = contactRecordRepository.findByItemIdOrderByCreateTimeDesc(itemId);
        return convertToContactResponses(records);
    }

    @Override
    public List<ItemContactResponse> getContactRecordsByUserId(Long userId) {
        log.info("查詢用戶聯絡記錄，用戶ID：{}", userId);

        List<ItemContactRecord> records = contactRecordRepository.findByUserIdOrderByCreateTimeDesc(userId);
        return convertToContactResponses(records);
    }

    @Override
    @Transactional
    public void updateContactStatus(Long recordId, Byte status) {
        log.info("更新聯絡記錄狀態，記錄ID：{}，新狀態：{}", recordId, status);

        ItemContactRecord record = contactRecordRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException("查無該聯絡記錄"));

        record.setContactStatus(status);
        contactRecordRepository.save(record);

        log.info("聯絡記錄狀態更新成功");
    }

    @Override
    public boolean existsContactRecord(Long itemId, Long userId) {
        return contactRecordRepository.existsByItemIdAndUserId(itemId, userId);
    }

    @Override
    @Transactional
    public void deleteContactRecord(Long recordId) {
        log.info("刪除聯絡記錄，記錄ID：{}", recordId);

        if (!contactRecordRepository.existsById(recordId)) {
            throw new BusinessException("查無該聯絡記錄");
        }

        contactRecordRepository.deleteById(recordId);
        log.info("聯絡記錄刪除成功");
    }

    @Override
    public List<ItemContactRecord> getUnnotifiedRecords() {
        return contactRecordRepository.findUnnotifiedRecords();
    }

    @Override
    @Transactional
    public void batchUpdateContactStatus(List<Long> recordIds, Byte status) {
        log.info("批量更新聯絡記錄狀態，記錄數：{}，新狀態：{}", recordIds.size(), status);

        List<ItemContactRecord> records = contactRecordRepository.findAllById(recordIds);
        
        records.forEach(record -> record.setContactStatus(status));
        
        contactRecordRepository.saveAll(records);
        log.info("批量更新聯絡記錄狀態完成");
    }

    @Override
    public Long countContactsByItemId(Long itemId) {
        return contactRecordRepository.countDistinctUsersByItemId(itemId);
    }

    @Override
    public Long countContactsByUserId(Long userId) {
        return contactRecordRepository.countByUserId(userId);
    }

    // ========== 私有輔助方法 ==========

    private void validateContactRequest(ItemContactRequest request) {
        if (request == null) {
            throw new BusinessException("請求不能為空");
        }
        if (request.getItemId() == null) {
            throw new BusinessException("商品ID不能為空");
        }
        if (!StringUtils.hasText(request.getUserAccount())) {
            throw new BusinessException("使用者帳號不能為空");
        }
    }

    private ItemContactRecord buildContactRecord(ItemContactRequest request, Long userId) {
        ItemContactRecord contactRecord = new ItemContactRecord();
        
        contactRecord.setItemId(request.getItemId());
        contactRecord.setUserId(userId);
        contactRecord.setContactStatus(ContactStatus.NOT_NOTIFIED.getValue());
        contactRecord.setContactMessage(request.getContactMessage());

        return contactRecord;
    }

    private List<ItemContactResponse> convertToContactResponses(List<ItemContactRecord> records) {
        return records.stream()
                .map(this::convertToContactResponse)
                .collect(Collectors.toList());
    }

    private ItemContactResponse convertToContactResponse(ItemContactRecord record) {
        ItemContactResponse response = new ItemContactResponse();
        
        response.setRecordId(String.valueOf(record.getRecordId()));
        response.setItemId(String.valueOf(record.getItemId()));
        response.setUserId(String.valueOf(record.getUserId()));
        response.setContactStatus(ContactStatus.getDescriptionFromValue(record.getContactStatus()));
        response.setContactMessage(record.getContactMessage());

        // 設置格式化的創建時間
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm");
        response.setCreateTime(record.getCreateTime().format(formatter));

        // 設置商品信息
        marketItemRepository.findById(record.getItemId()).ifPresent(item -> {
            response.setItemName(item.getItemName());
        });

        // 設置用戶信息
        sysUserRepository.findById(record.getUserId()).ifPresent(user -> {
            response.setUserName(user.getUserName());
            response.setUserNickname(user.getNickName());
            response.setUserAccount(user.getUserAccount());
        });

        return response;
    }
}
