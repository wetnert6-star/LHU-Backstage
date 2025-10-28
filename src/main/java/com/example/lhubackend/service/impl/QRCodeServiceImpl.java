package com.example.lhubackend.service.impl;

import com.example.lhubackend.service.QRCodeService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class QRCodeServiceImpl implements QRCodeService {

    @Value("${qrcode.secret.key:LHU-Campus-QRCode-Secret-Key-2025}")
    private String secretKey;

    @Value("${qrcode.upload.dir:uploads/qrcodes}")
    private String uploadDir;

    private static final String HMAC_ALGORITHM = "HmacSHA256";

    @Override
    public String generateSignature(String studentId) {
        try {
            Mac hmacSha256 = Mac.getInstance(HMAC_ALGORITHM);
            SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(), HMAC_ALGORITHM);
            hmacSha256.init(secretKeySpec);
            
            byte[] signatureBytes = hmacSha256.doFinal(studentId.getBytes());
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signatureBytes);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to generate signature", e);
        }
    }

    @Override
    public boolean verifySignature(String studentId, String signature) {
        String expectedSignature = generateSignature(studentId);
        return expectedSignature.equals(signature);
    }

    @Override
    public File generateQRCodeImage(String studentId, String signature, int width, int height) throws Exception {
        String qrContent = getQRCodeContent(studentId, signature);
        
        // 確保上傳目錄存在
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // 設定 QR Code 參數
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 1);

        // 生成 QR Code
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(qrContent, BarcodeFormat.QR_CODE, width, height, hints);

        // 儲存為 PNG 檔案
        String fileName = studentId + "_qrcode.png";
        Path path = FileSystems.getDefault().getPath(uploadDir, fileName);
        MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);

        return path.toFile();
    }

    @Override
    public String getQRCodeContent(String studentId, String signature) {
        // QR Code 內容格式: sid=學號&sig=簽章
        return String.format("sid=%s&sig=%s", studentId, signature);
    }
}
