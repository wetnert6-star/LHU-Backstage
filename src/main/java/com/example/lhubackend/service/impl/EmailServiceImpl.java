package com.example.lhubackend.service.impl;

import com.example.lhubackend.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.File;

/**
 * 郵件服務實現類
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@company.com}")
    private String defaultFromEmail;

    @Override
    public void sendSimpleMail(String to, String subject, String content) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(defaultFromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);
            
            mailSender.send(message);
            log.info("簡單郵件發送成功，收件人：{}", to);
        } catch (Exception e) {
            log.error("簡單郵件發送失敗，收件人：{}", to, e);
            throw new RuntimeException("郵件發送失敗", e);
        }
    }

    @Override
    public void sendHtmlMail(String to, String subject, String htmlContent) {
        sendHtmlMail(defaultFromEmail, to, subject, htmlContent);
    }

    @Override
    public void sendHtmlMail(String from, String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true); // true表示支持HTML格式
            
            mailSender.send(message);
            log.info("HTML郵件發送成功，收件人：{}", to);
        } catch (MessagingException e) {
            log.error("HTML郵件發送失敗，收件人：{}", to, e);
            throw new RuntimeException("郵件發送失敗", e);
        }
    }

    @Override
    public void sendAttachmentMail(String to, String subject, String content, String filePath, String fileName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(defaultFromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);
            
            // 添加附件
            FileSystemResource file = new FileSystemResource(new File(filePath));
            helper.addAttachment(fileName, file);
            
            mailSender.send(message);
            log.info("帶附件郵件發送成功，收件人：{}，附件：{}", to, fileName);
        } catch (MessagingException e) {
            log.error("帶附件郵件發送失敗，收件人：{}", to, e);
            throw new RuntimeException("郵件發送失敗", e);
        }
    }

    @Override
    public void sendItemContactNotification(String senderName, String senderAccount, 
                                          String recipientAccount, String itemName, 
                                          String itemPrice, String itemInfo, String itemType) {
        String subject = "您的" + itemType + "「" + itemName + "」有人詢問";
        
        StringBuilder content = new StringBuilder();
        content.append("<!DOCTYPE html>")
                .append("<html><head><meta charset='UTF-8'></head><body>")
                .append("<div style='font-family: Arial, sans-serif; line-height: 1.6; color: #333;'>")
                .append("<h2 style='color: #2c3e50;'>商品聯絡通知</h2>")
                .append("<p>您好，</p>")
                .append("<p>用戶 <strong>").append(senderName).append("</strong> 對您").append(itemType)
                .append("「<strong>").append(itemName).append("</strong>」表示興趣，並希望與您聯繫。</p>")
                .append("<div style='background-color: #f8f9fa; padding: 15px; border-left: 4px solid #007bff; margin: 20px 0;'>")
                .append("<h3 style='margin-top: 0; color: #495057;'>商品詳情：</h3>")
                .append("<p><strong>商品名稱：</strong>").append(itemName).append("</p>")
                .append("<p><strong>價格：</strong>NT$ ").append(itemPrice).append("</p>")
                .append("<p><strong>描述：</strong>").append(itemInfo).append("</p>")
                .append("</div>")
                .append("<div style='background-color: #e9ecef; padding: 15px; border-radius: 5px; margin: 20px 0;'>")
                .append("<h3 style='margin-top: 0; color: #495057;'>聯絡資訊：</h3>")
                .append("<p><strong>聯絡人：</strong>").append(senderName).append("</p>")
                .append("<p><strong>郵箱：</strong>").append(senderAccount).append("</p>")
                .append("</div>")
                .append("<p style='color: #6c757d;'>請及時回覆該用戶的詢問。</p>")
                .append("<hr style='border: none; border-top: 1px solid #dee2e6; margin: 30px 0;'>")
                .append("<p style='font-size: 12px; color: #6c757d;'>此郵件由系統自動發送，請勿直接回覆。</p>")
                .append("</div></body></html>");
        
        sendHtmlMail(recipientAccount, subject, content.toString());
    }

    @Override
    public void sendItemStatusChangeNotification(String recipientAccount, String itemName, 
                                               String oldStatus, String newStatus) {
        String subject = "商品狀態變更通知 - " + itemName;
        
        StringBuilder content = new StringBuilder();
        content.append("<!DOCTYPE html>")
                .append("<html><head><meta charset='UTF-8'></head><body>")
                .append("<div style='font-family: Arial, sans-serif; line-height: 1.6; color: #333;'>")
                .append("<h2 style='color: #2c3e50;'>商品狀態變更通知</h2>")
                .append("<p>您好，</p>")
                .append("<p>您的商品「<strong>").append(itemName).append("</strong>」的狀態已更新。</p>")
                .append("<div style='background-color: #f8f9fa; padding: 15px; border-left: 4px solid #28a745; margin: 20px 0;'>")
                .append("<p><strong>原狀態：</strong>").append(oldStatus).append("</p>")
                .append("<p><strong>新狀態：</strong>").append(newStatus).append("</p>")
                .append("</div>")
                .append("<p style='color: #6c757d;'>如有疑問，請聯繫客服。</p>")
                .append("<hr style='border: none; border-top: 1px solid #dee2e6; margin: 30px 0;'>")
                .append("<p style='font-size: 12px; color: #6c757d;'>此郵件由系統自動發送，請勿直接回覆。</p>")
                .append("</div></body></html>");
        
        sendHtmlMail(recipientAccount, subject, content.toString());
    }

    @Override
    public void sendTestMail(String recipientAccount) {
        String subject = "測試通知郵件";
        
        StringBuilder content = new StringBuilder();
        content.append("<!DOCTYPE html>")
                .append("<html><head><meta charset='UTF-8'></head><body>")
                .append("<div style='font-family: Arial, sans-serif; line-height: 1.6; color: #333;'>")
                .append("<h2 style='color: #2c3e50;'>測試郵件</h2>")
                .append("<p>親愛的用戶：</p>")
                .append("<p>這是一封測試郵件，用於驗證郵件發送功能是否正常。</p>")
                .append("<div style='background-color: #f8f9fa; padding: 15px; border-left: 4px solid #17a2b8; margin: 20px 0;'>")
                .append("<h3 style='margin-top: 0; color: #495057;'>測試內容：</h3>")
                .append("<p><strong>發送時間：</strong>").append(java.time.LocalDateTime.now()).append("</p>")
                .append("<p><strong>測試功能：</strong>二手市集郵件通知系統</p>")
                .append("</div>")
                .append("<p style='color: #28a745;'>如果您收到此郵件，表示郵件系統運作正常。</p>")
                .append("<p style='color: #6c757d;'>請忽略此郵件。</p>")
                .append("<hr style='border: none; border-top: 1px solid #dee2e6; margin: 30px 0;'>")
                .append("<p style='font-size: 12px; color: #6c757d;'>此郵件由系統自動發送，請勿直接回覆。</p>")
                .append("</div></body></html>");
        
        sendHtmlMail(recipientAccount, subject, content.toString());
    }
}
