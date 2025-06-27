package com.ruoyi.common.utils;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.util.HashMap;
import java.util.Map;

public class QRCodeGenerator {

//    public static void main(String[] args) {
//        String content = "http://nx8tt0562454.vicp.fun/#/pages/visitor/door/doorDetail?applyId=45"; // 二维码内容
//        String outputPath = "C:\\qrcode.png";    // 输出路径（需管理员权限写入C盘）
//        int width = 300;  // 二维码宽度
//        int height = 300; // 二维码高度
//
//        generateQRCode(content, outputPath, width, height);
//    }

    public static void generateQRCode(String content, String outputPath, int width, int height) {
        try {
            // 配置二维码参数
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8"); // 字符编码
            hints.put(EncodeHintType.MARGIN, 2);              // 边距（像素）

            // 生成二维码矩阵
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(
                    content,
                    BarcodeFormat.QR_CODE,
                    width,
                    height,
                    hints
            );

            // 保存为图片
            File outputFile = new File(outputPath);
            MatrixToImageWriter.writeToPath(
                    bitMatrix,
                    "PNG",
                    FileSystems.getDefault().getPath(outputFile.getAbsolutePath())
            );

            System.out.println("二维码已生成至: " + outputPath);
        } catch (WriterException | IOException e) {
            System.err.println("生成二维码失败: " + e.getMessage());
        }
    }
}
