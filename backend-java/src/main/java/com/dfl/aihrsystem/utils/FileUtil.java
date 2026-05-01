package com.dfl.aihrsystem.utils;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

public class FileUtil {

    private static final Tika tika = new Tika();

    /**
     * 计算文件哈希值
     *
     * @param file 上传的文件
     * @return 文件的 MD5 哈希值
     * @throws IOException 如果文件读取失败
     */
    public static String calculateFileHash(MultipartFile file) throws IOException {
        try (InputStream inputStream = file.getInputStream()) {
            return DigestUtils.md5Hex(inputStream);
        }
    }

    /**
     * 解析文件内容
     *
     * @param filePath 文件路径
     * @return 解析后的文本内容
     * @throws IOException 如果文件读取失败
     * @throws TikaException 如果文件解析失败
     */
    public static String parseFile(String filePath) throws IOException, TikaException {
        File file = new File(filePath);
        return tika.parseToString(file);
    }

    /**
     * 解析简历文件内容
     *
     * @param filePath 文件路径
     * @return 解析后的文本内容
     * @throws IOException 如果文件读取失败
     * @throws TikaException 如果文件解析失败
     */
    public static String parseResume(String filePath) throws IOException, TikaException {
        return parseFile(filePath);
    }

    /**
     * 生成唯一文件名
     *
     * @param originalFileName 原始文件名
     * @return 唯一的文件名
     */
    public static String generateUniqueFileName(String originalFileName) {
        String extension = originalFileName.substring(originalFileName.lastIndexOf('.'));
        return UUID.randomUUID().toString() + extension;
    }

    /**
     * 存储文件到本地
     *
     * @param file 上传的文件
     * @param fileName 文件名
     * @param storagePath 存储路径
     * @return 文件存储的完整路径
     * @throws IOException 如果文件存储失败
     */
    public static String storeFile(MultipartFile file, String fileName, String storagePath) throws IOException {
        // 创建存储目录
        File directory = new File(storagePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // 存储文件
        Path filePath = Paths.get(storagePath, fileName);
        Files.write(filePath, file.getBytes());

        return filePath.toString();
    }


    /**
     * 计算文件哈希（SHA-256）,为了RAG
     */
    public static String calculateFileHash2SHA(MultipartFile file) throws IOException {
        return sha256(file.getInputStream());
    }

    private static String sha256(InputStream is) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            DigestInputStream dis = new DigestInputStream(is, digest);

            byte[] buffer = new byte[8192];
            while (dis.read(buffer) != -1) {}

            byte[] hash = digest.digest();

            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                String s = Integer.toHexString(0xff & b);
                if (s.length() == 1) hex.append('0');
                hex.append(s);
            }

            return hex.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}