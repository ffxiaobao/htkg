package com.htkg.htkgbackend.util;

import java.util.Arrays;
import java.util.List;

/**
 * 文件类型常量类
 * 定义允许上传的文件类型、后缀和文件头信息
 */
public class FileTypeConstants {

    // 文件类型分类
    public static final String FILE_OFFICE = "office";
    public static final String FILE_IMG = "img";
    public static final String FILE_AUDIO = "audio";
    public static final String FILE_VIDEO = "video";
    public static final String FILE_PDF = "pdf";

    // 错误消息
    public static final String FILE_SUFFIX_ERROR = "文件后缀不正确或文件不存在";
    public static final String FILE_TYPE_ERROR = "文件类型不正确";
    public static final String FILE_HEADER_ERROR = "文件头不正确";
    public static final String FILE_SIZE_ERROR = "文件过大";

    // 文件后缀白名单
    public static final List<String> FILE_SUFFIX_OFFICE = Arrays.asList(
            "csv","doc", "docx", "xls", "xlsx", "ppt", "pptx");
    public static final List<String> FILE_SUFFIX_IMG = Arrays.asList("png", "jpeg", "jpg");
    public static final List<String> FILE_SUFFIX_AUDIO = Arrays.asList("mp3");
    public static final List<String> FILE_SUFFIX_VIDEO = Arrays.asList("mp4");
    public static final List<String> FILE_SUFFIX_PDF = Arrays.asList("pdf");

    // MIME类型白名单
    public static final List<String> FILE_TYPE_OFFICE = Arrays.asList(
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.ms-powerpoint",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation"
    );
    public static final List<String> FILE_TYPE_IMG = Arrays.asList("image/png", "image/jpeg");
    public static final List<String> FILE_TYPE_AUDIO = Arrays.asList("audio/mpeg");
    public static final List<String> FILE_TYPE_VIDEO = Arrays.asList("video/mp4");
    public static final List<String> FILE_TYPE_PDF = Arrays.asList("application/pdf");

    // 文件头定义
    public static final String FILE_HEADER_OFFICE = "D0CF11E0"; // doc、xls、ppt
    public static final String FILE_HEADER_OFFICEX = "504B0304"; // docx、xlsx、pptx
    public static final String FILE_HEADER_PNG = "89504E47";
    public static final String FILE_HEADER_JPG = "FFD8FF"; // jpeg jpg 是一样的
    public static final String FILE_HEADER_MP3 = "494433";
    public static final String FILE_HEADER_MP4 = "000000";
    public static final String FILE_HEADER_PDF = "25504446";

    // 文件大小限制（单位：KB）
    public static final long FILE_MAXSIZE_OFFICE = 300 * 1024; // 300MB
    public static final long FILE_MAXSIZE_IMG = 100 * 1024; // 100MB
    public static final long FILE_MAXSIZE_AUDIO = 300 * 1024; // 300MB
    public static final long FILE_MAXSIZE_VIDEO = 1000 * 1024; // 1000MB
    public static final long FILE_MAXSIZE_PDF = 20 * 1024; // 20MB
}
