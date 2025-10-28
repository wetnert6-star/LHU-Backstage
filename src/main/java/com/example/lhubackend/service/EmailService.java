package com.example.lhubackend.service;

/**
 * 郵件服務接口
 */
public interface EmailService {

    /**
     * 發送簡單文本郵件
     */
    void sendSimpleMail(String to, String subject, String content);

    /**
     * 發送HTML格式郵件
     */
    void sendHtmlMail(String to, String subject, String htmlContent);

    /**
     * 發送HTML格式郵件（指定寄件者）
     */
    void sendHtmlMail(String from, String to, String subject, String htmlContent);

    /**
     * 發送帶附件的郵件
     */
    void sendAttachmentMail(String to, String subject, String content, String filePath, String fileName);

    /**
     * 發送商品聯絡通知郵件
     */
    void sendItemContactNotification(String senderName, String senderAccount, 
                                   String recipientAccount, String itemName, 
                                   String itemPrice, String itemInfo, String itemType);

    /**
     * 發送商品狀態變更通知郵件
     */
    void sendItemStatusChangeNotification(String recipientAccount, String itemName, 
                                        String oldStatus, String newStatus);

    /**
     * 發送測試郵件
     */
    void sendTestMail(String recipientAccount);
}
