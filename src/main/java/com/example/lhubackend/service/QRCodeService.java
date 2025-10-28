package com.example.lhubackend.service;

import java.io.File;

public interface QRCodeService {
    
    /**
     * 生成 QR Code 簽章
     * @param studentId 學號
     * @return 簽章字串
     */
    String generateSignature(String studentId);
    
    /**
     * 驗證 QR Code 簽章
     * @param studentId 學號
     * @param signature 簽章
     * @return 是否有效
     */
    boolean verifySignature(String studentId, String signature);
    
    /**
     * 生成 QR Code 圖片
     * @param studentId 學號
     * @param signature 簽章
     * @param width 寬度
     * @param height 高度
     * @return QR Code 圖片檔案
     */
    File generateQRCodeImage(String studentId, String signature, int width, int height) throws Exception;
    
    /**
     * 取得 QR Code 內容 (學號 + 簽章)
     * @param studentId 學號
     * @param signature 簽章
     * @return QR Code 內容字串
     */
    String getQRCodeContent(String studentId, String signature);
}
