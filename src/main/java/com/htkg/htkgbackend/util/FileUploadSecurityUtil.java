package com.htkg.htkgbackend.util;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
/**
 * 文件上传安全工具类
 * 提供全面的文件上传安全检查功能
 */
public class FileUploadSecurityUtil {

    /**
     * 验证文件上传安全性
     */
    public static SecurityResult validateFileUpload(MultipartFile file, String fileCategory) {
        SecurityResult result = new SecurityResult();

        // 检查文件是否为空
        if (file.isEmpty()) {
            result.setSuccess(false);
            result.setMessage("文件不能为空");
            return result;
        }

        // 验证文件后缀
        if (!validateFileSuffix(file, fileCategory)) {
            result.setSuccess(false);
            result.setMessage(FileTypeConstants.FILE_SUFFIX_ERROR);
            return result;
        }

        // 验证文件类型
        if (!validateFileType(file, fileCategory)) {
            result.setSuccess(false);
            result.setMessage(FileTypeConstants.FILE_TYPE_ERROR);
            return result;
        }

        // 验证文件大小
//        if (!validateFileSize(file, fileCategory)) {
//            result.setSuccess(false);
//            result.setMessage(FileTypeConstants.FILE_SIZE_ERROR);
//            return result;
//        }
//
//        // 验证文件头
//        if (!validateFileHeader(file, fileCategory)) {
//            result.setSuccess(false);
//            result.setMessage(FileTypeConstants.FILE_HEADER_ERROR);
//            return result;
//        }

        result.setSuccess(true);
        result.setMessage("文件验证通过");
        return result;
    }

    /**
     * 验证文件后缀
     */
    private static boolean validateFileSuffix(MultipartFile file, String fileCategory) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            return false;
        }

        String fileSuffix = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        List<String> allowedSuffixes = getAllowedSuffixes(fileCategory);

        return allowedSuffixes.contains(fileSuffix);
    }

    /**
     * 验证文件MIME类型
     */
    private static boolean validateFileType(MultipartFile file, String fileCategory) {
        String contentType = file.getContentType();
        List<String> allowedTypes = getAllowedTypes(fileCategory);

        return allowedTypes.contains(contentType);
    }

    /**
     * 验证文件大小
     */
    private static boolean validateFileSize(MultipartFile file, String fileCategory) {
        long fileSize = file.getSize() / 1024; // 转换为KB
        long maxSize = getMaxFileSize(fileCategory);

        return fileSize <= maxSize;
    }

    /**
     * 验证文件头
     */
    private static boolean validateFileHeader(MultipartFile file, String fileCategory) {
        try (InputStream inputStream = file.getInputStream()) {
            byte[] headerBytes = new byte[8];
            int bytesRead = inputStream.read(headerBytes, 0, 8);

            if (bytesRead < 4) {
                return false;
            }

            String actualHeader = bytesToHex(Arrays.copyOf(headerBytes, 4));
            String expectedHeader = getExpectedFileHeader(fileCategory, getFileSuffix(file));

            return actualHeader.startsWith(expectedHeader);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * 生成安全的文件名
     */
    public static String generateSecureFileName(String username, String fileSuffix) {
        try {
            String timestamp = String.valueOf(System.currentTimeMillis());
            String baseString = username + timestamp;

            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(baseString.getBytes());

            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString() + "." + fileSuffix;
        } catch (Exception e) {
            // 如果MD5失败，使用UUID作为备选方案
            return UUID.randomUUID().toString() + "." + fileSuffix;
        }
    }

    /**
     * 安全保存文件
     */
    public static String saveFileSecurely(MultipartFile file, String username,
                                          String uploadDir, String fileCategory) throws IOException {
        // 验证目录安全性
        Path uploadPath = Paths.get(uploadDir).normalize();
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // 生成安全文件名
        String fileSuffix = getFileSuffix(file);
        String secureFileName = generateSecureFileName(username, fileSuffix);

        // 保存文件
        Path filePath = uploadPath.resolve(secureFileName).normalize();
        Files.write(filePath, file.getBytes());

        return filePath.toString();
    }

    // 辅助方法
    private static List<String> getAllowedSuffixes(String fileCategory) {
        switch (fileCategory) {
            case FileTypeConstants.FILE_OFFICE: return FileTypeConstants.FILE_SUFFIX_OFFICE;
            case FileTypeConstants.FILE_IMG: return FileTypeConstants.FILE_SUFFIX_IMG;
            case FileTypeConstants.FILE_AUDIO: return FileTypeConstants.FILE_SUFFIX_AUDIO;
            case FileTypeConstants.FILE_VIDEO: return FileTypeConstants.FILE_SUFFIX_VIDEO;
            case FileTypeConstants.FILE_PDF: return FileTypeConstants.FILE_SUFFIX_PDF;
            default: return Arrays.asList();
        }
    }

    private static List<String> getAllowedTypes(String fileCategory) {
        switch (fileCategory) {
            case FileTypeConstants.FILE_OFFICE: return FileTypeConstants.FILE_TYPE_OFFICE;
            case FileTypeConstants.FILE_IMG: return FileTypeConstants.FILE_TYPE_IMG;
            case FileTypeConstants.FILE_AUDIO: return FileTypeConstants.FILE_TYPE_AUDIO;
            case FileTypeConstants.FILE_VIDEO: return FileTypeConstants.FILE_TYPE_VIDEO;
            case FileTypeConstants.FILE_PDF: return FileTypeConstants.FILE_TYPE_PDF;
            default: return Arrays.asList();
        }
    }

    private static long getMaxFileSize(String fileCategory) {
        switch (fileCategory) {
            case FileTypeConstants.FILE_OFFICE: return FileTypeConstants.FILE_MAXSIZE_OFFICE;
            case FileTypeConstants.FILE_IMG: return FileTypeConstants.FILE_MAXSIZE_IMG;
            case FileTypeConstants.FILE_AUDIO: return FileTypeConstants.FILE_MAXSIZE_AUDIO;
            case FileTypeConstants.FILE_VIDEO: return FileTypeConstants.FILE_MAXSIZE_VIDEO;
            case FileTypeConstants.FILE_PDF: return FileTypeConstants.FILE_MAXSIZE_PDF;
            default: return 0;
        }
    }

    private static String getExpectedFileHeader(String fileCategory, String fileSuffix) {
        if (FileTypeConstants.FILE_OFFICE.equals(fileCategory)) {
            return "docx".equals(fileSuffix) || "xlsx".equals(fileSuffix) || "pptx".equals(fileSuffix)
                    ? FileTypeConstants.FILE_HEADER_OFFICEX
                    : FileTypeConstants.FILE_HEADER_OFFICE;
        }

        switch (fileCategory) {
            case FileTypeConstants.FILE_IMG:
                return "png".equals(fileSuffix)
                        ? FileTypeConstants.FILE_HEADER_PNG
                        : FileTypeConstants.FILE_HEADER_JPG;
            case FileTypeConstants.FILE_AUDIO: return FileTypeConstants.FILE_HEADER_MP3;
            case FileTypeConstants.FILE_VIDEO: return FileTypeConstants.FILE_HEADER_MP4;
            case FileTypeConstants.FILE_PDF: return FileTypeConstants.FILE_HEADER_PDF;
            default: return "";
        }
    }

    private static String getFileSuffix(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            return "";
        }
        return originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }

    /**
     * 安全验证结果类
     */
    public static class SecurityResult {
        private Boolean success;
        private String message;
        private String secureFileName;

        // getters and setters
        public Boolean isSuccess() { return success; }
        public void setSuccess(Boolean success) { this.success = success; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public String getSecureFileName() { return secureFileName; }
        public void setSecureFileName(String secureFileName) {
            this.secureFileName = secureFileName;
        }
    }
}