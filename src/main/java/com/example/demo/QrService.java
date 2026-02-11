package com.example.demo;

import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;

@Service
public class QrService {

    // ✅ Generate unique file name for each QR
    public String generateUniqueFileName(String baseName) {
        return baseName + "_" + System.currentTimeMillis() + ".png";
    }

    // ✅ Generate QR code and store inside static folder
    public String generateQRCode(String data, String fileName) throws WriterException, IOException {
        String outputDir = "src/main/resources/static/";
        File dir = new File(outputDir);
        if (!dir.exists()) dir.mkdirs();

        Path path = FileSystems.getDefault().getPath(outputDir + fileName);
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, 300, 300);
        MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);

        return "/" + fileName; // Accessible from browser
    }

    // ✅ Decode a QR code image file (if used anywhere)
    public String decodeQRCode(File qrFile) throws IOException, NotFoundException {
        BufferedImage bufferedImage = ImageIO.read(qrFile);
        if (bufferedImage == null) {
            throw new IOException("Invalid QR image file");
        }

        LuminanceSource source = new BufferedImageLuminanceSource(bufferedImage);
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
        Result result = new MultiFormatReader().decode(bitmap);
        return result.getText();
    }
}
