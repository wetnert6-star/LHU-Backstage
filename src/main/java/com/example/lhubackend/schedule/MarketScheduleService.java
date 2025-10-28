package com.example.lhubackend.schedule;

import com.example.lhubackend.entity.ItemContactRecord;
import com.example.lhubackend.entity.MarketItem;
import com.example.lhubackend.entity.SysUser;
import com.example.lhubackend.enums.ContactStatus;
import com.example.lhubackend.enums.ItemStatus;
import com.example.lhubackend.enums.ItemType;
import com.example.lhubackend.repository.ItemContactRecordRepository;
import com.example.lhubackend.repository.MarketItemRepository;
import com.example.lhubackend.repository.SysUserRepository;
import com.example.lhubackend.service.EmailService;
import com.example.lhubackend.service.MarketItemService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * 二手市集排程任務服務
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MarketScheduleService {

    private final MarketItemService marketItemService;
    private final ItemContactRecordRepository contactRecordRepository;
    private final MarketItemRepository marketItemRepository;
    private final SysUserRepository sysUserRepository;
    private final EmailService emailService;

    /**
     * 每天凌晨2點執行，更新過期商品狀態
     */
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void updateExpiredItemsStatus() {
        log.info("開始執行過期商品狀態更新任務");
        
        try {
            marketItemService.updateExpiredItemsStatus();
            log.info("過期商品狀態更新任務完成");
        } catch (Exception e) {
            log.error("過期商品狀態更新任務執行失敗", e);
        }
    }

    /**
     * 每10分鐘執行一次，處理未發送通知的聯絡記錄
     */
    @Scheduled(fixedRate = 600000) // 10分鐘 = 600000毫秒
    @Transactional
    public void processItemContactNotifications() {
        log.info("開始處理未發送的物品聯絡通知");

        try {
            // 查詢所有未發送通知的聯絡記錄
            List<ItemContactRecord> unnotifiedRecords = contactRecordRepository
                    .findByContactStatus(ContactStatus.NOT_NOTIFIED.getValue());

            log.info("找到 {} 筆未發送通知的聯絡記錄", unnotifiedRecords.size());

            // 逐筆處理聯絡記錄
            for (ItemContactRecord record : unnotifiedRecords) {
                processContactRecord(record);
            }

            log.info("物品聯絡通知處理完成");
        } catch (Exception e) {
            log.error("處理物品聯絡通知時發生錯誤", e);
        }
    }

    /**
     * 每小時執行一次，清理過期的臨時文件
     */
    @Scheduled(fixedRate = 3600000) // 1小時 = 3600000毫秒
    public void cleanupTemporaryFiles() {
        log.info("開始清理過期的臨時文件");
        
        try {
            // 這裡可以添加清理臨時文件的邏輯
            // 例如：清理超過24小時的臨時圖片文件
            
            log.info("臨時文件清理完成");
        } catch (Exception e) {
            log.error("臨時文件清理失敗", e);
        }
    }

    /**
     * 每天早上8點執行，發送每日統計報告（可選）
     */
    @Scheduled(cron = "0 0 8 * * ?")
    public void sendDailyReport() {
        log.info("開始生成每日統計報告");
        
        try {
            // 這裡可以添加生成和發送每日報告的邏輯
            
            log.info("每日統計報告發送完成");
        } catch (Exception e) {
            log.error("每日統計報告發送失敗", e);
        }
    }

    // ========== 私有輔助方法 ==========

    /**
     * 處理單筆聯絡記錄
     */
    private void processContactRecord(ItemContactRecord record) {
        try {
            // 1. 查詢寄件者資訊
            Optional<SysUser> senderOpt = sysUserRepository.findById(record.getUserId());
            if (!senderOpt.isPresent()) {
                log.warn("找不到寄件者資訊，userId: {}", record.getUserId());
                return;
            }
            SysUser sender = senderOpt.get();

            // 2. 查詢物品資訊，並確認物品狀態為上架中
            Optional<MarketItem> marketItemOpt = marketItemRepository.findById(record.getItemId());
            if (!marketItemOpt.isPresent()) {
                log.warn("找不到物品資訊，itemId: {}", record.getItemId());
                return;
            }
            MarketItem marketItem = marketItemOpt.get();

            if (marketItem.getItemStatus() != ItemStatus.ON_AUCTION.getValue()) {
                log.warn("物品狀態不是上架中，itemId: {}, 當前狀態: {}",
                        record.getItemId(), marketItem.getItemStatus());
                return;
            }

            // 3. 查詢收件者資訊
            Optional<SysUser> recipientOpt = sysUserRepository.findById(marketItem.getItemPrincipal());
            if (!recipientOpt.isPresent()) {
                log.warn("找不到收件者資訊，itemPrincipal: {}", marketItem.getItemPrincipal());
                return;
            }
            SysUser recipient = recipientOpt.get();

            // 4. 發送郵件通知
            boolean emailSent = sendNotificationEmail(sender, recipient, marketItem);

            // 5. 更新聯絡記錄狀態
            if (emailSent) {
                record.setContactStatus(ContactStatus.NOTIFIED.getValue());
                contactRecordRepository.save(record);
                log.info("成功發送通知並更新聯絡記錄狀態，recordId: {}", record.getRecordId());
            }
        } catch (Exception e) {
            log.error("處理聯絡記錄時發生錯誤，recordId: {}", record.getRecordId(), e);
        }
    }

    /**
     * 發送通知郵件
     */
    private boolean sendNotificationEmail(SysUser sender, SysUser recipient, MarketItem marketItem) {
        try {
            // 確定交易類型文字
            String itemTypeText;
            if (marketItem.getItemType() == ItemType.BUY.getValue()) {
                itemTypeText = "要買的物品";
            } else if (marketItem.getItemType() == ItemType.SELL.getValue()) {
                itemTypeText = "要賣的物品";
            } else {
                itemTypeText = "物品"; // 預設文案
            }

            // 格式化價格為千分位
            String formattedPrice;
            if (marketItem.getItemPrice() != null) {
                NumberFormat formatter = NumberFormat.getInstance(Locale.US);
                formattedPrice = formatter.format(marketItem.getItemPrice());
            } else {
                formattedPrice = "未設定";
            }

            // 發送通知郵件
            emailService.sendItemContactNotification(
                    sender.getUserName(),
                    sender.getUserAccount(),
                    recipient.getUserAccount(),
                    marketItem.getItemName(),
                    formattedPrice,
                    marketItem.getItemInfo(),
                    itemTypeText
            );

            log.info("成功發送通知郵件給 {}", recipient.getUserAccount());
            return true;
        } catch (Exception e) {
            log.error("發送通知郵件時發生錯誤", e);
            return false;
        }
    }
}
