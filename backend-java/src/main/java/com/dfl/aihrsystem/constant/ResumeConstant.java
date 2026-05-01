package com.dfl.aihrsystem.constant;

public class ResumeConstant {
    // 简历状态常量
    public static final String RESUME_STATUS_PENDING = "PENDING";
    public static final String RESUME_STATUS_PARSING = "PARSING";
    public static final String RESUME_STATUS_PROCESSING = "PROCESSING";
    public static final String RESUME_STATUS_COMPLETED = "COMPLETED";
    public static final String RESUME_STATUS_FAILED = "FAILED";

    // 提示信息常量
    public static final String FILE_UPLOAD_SUCCESS = "文件上传成功";
    public static final String FILE_UPLOAD_FAILED = "文件上传失败";
    public static final String FILE_TYPE_NOT_SUPPORTED = "不支持的文件类型";
    public static final String FILE_DUPLICATE = "文件已存在";
    public static final String FILE_PARSE_FAILED = "文件解析失败";
    public static final String DATABASE_SAVE_FAILED = "数据库保存失败";
    public static final String REDIS_STREAM_SEND_FAILED = "Redis Stream 发送失败";

    // 文件存储路径常量
    public static final String RESUME_STORAGE_PATH = "resumes/";

    // 最大重试次数
    public static final int MAX_RETRY_COUNT = 3;

    // Redis Stream 常量
    public static final String RESUME_STREAM_KEY = "resume-stream";
    public static final String RESUME_GROUP_NAME = "resume-group";
}