package com.htkg.htkgbackend.util;

import java.io.File;
import java.io.IOException;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
public class FilePathValidator {

    /**
     * 校验文件路径是否安全
     * @param userInput 用户输入的文件路径
     //* @param baseDir 允许访问的基础目录
     * @return 是否安全
     */
    public static boolean isValidPath(String userInput) {
        if (userInput == null || userInput.trim().isEmpty()) {
            return false;
        }

        // 白名单验证：只允许字母、数字、下划线、点和横线
        if (!validateFileName(userInput)) {
            return false;
        }
        return true;
//
//        try {
//            File base = new File(baseDir);
//            File userFile = new File(baseDir, userInput);
//
//            // 获取规范化路径并验证是否在基准目录内
//            String canonicalPath = userFile.getCanonicalPath();
//            String baseCanonicalPath = base.getCanonicalPath();
//
//            return canonicalPath.startsWith(baseCanonicalPath);
//        } catch (IOException e) {
//            return false;
//        }
    }

    /**
     * 使用正则表达式验证文件名安全性
     */
    private static boolean validateFileName(String fileName) {
        // 安全文件名正则：字母开头，只包含字母、数字、下划线、点、横线和斜杠
        String regex = "^/([a-zA-Z0-9._-]+/)*[a-zA-Z0-9._-]+\\.[a-zA-Z0-9]+$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(fileName);

        boolean isValid = matcher.matches();
        return isValid;
    }

    /**
     * 路径规范化处理，移除危险字符
     */
    public static String sanitizePath(String inputPath) {
        if (inputPath == null) {
            return "";
        }
        // 移除路径遍历字符和非法字符
        return inputPath.replaceAll("\\.\\.", "")
                .replaceAll("/", "")
                .replaceAll("\\\\", "")
                .replaceAll("[\\s\\*\\?\\\"<>\\|]", "");
    }

    /**
     * 主方法 - 测试示例
     */
    public static void main(String[] args) {
        String baseDirectory = "/data/dz/Data/";

        // 测试用例
        String[] testPaths = {
                "/data/dz/Data/data.txt",
                "image.jpg",
                "../sensitive/passwd",
                "file with spaces.doc",
                "malicious\\path\\file.exe"
        };

        System.out.println("文件路径安全验证测试:");
        System.out.println("基础目录: " + baseDirectory);
        System.out.println("----------------------------------------");

        for (String path : testPaths) {
            boolean isValid = isValidPath(path);
            String sanitized = sanitizePath(path);

            System.out.println("输入: " + path);
            System.out.println("安全验证: " + (isValid ? "通过" : "失败"));
            System.out.println("规范化后: " + sanitized);
            System.out.println("----------------------------------------");
        }
    }
}

