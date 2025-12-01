package com.aba1.photoweb.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 文件上传工具类
 */
public class FileUploadUtil {

    // 文件上传根目录（可以配置到application.properties中）
    private static final String UPLOAD_ROOT_PATH = "D:/photo-uploads/";

    // 底片上传目录
    private static final String PHOTO_INIT_PATH = "photo_init/";

    // 成片上传目录
    private static final String PHOTO_FINAL_PATH = "photo_final/";

    /**
     * 上传底片
     *
     * @param file 文件
     * @return 文件相对路径
     */
    public static String uploadPhotoInit(MultipartFile file) throws IOException {
        return uploadFile(file, PHOTO_INIT_PATH);
    }

    /**
     * 上传成片
     *
     * @param file 文件
     * @return 文件相对路径
     */
    public static String uploadPhotoFinal(MultipartFile file) throws IOException {
        return uploadFile(file, PHOTO_FINAL_PATH);
    }

    /**
     * 通用文件上传方法
     *
     * @param file   文件
     * @param subDir 子目录
     * @return 文件相对路径
     */
    private static String uploadFile(MultipartFile file, String subDir) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("文件为空");
        }

        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IOException("文件名为空");
        }

        // 获取文件扩展名
        String extension = "";
        int dotIndex = originalFilename.lastIndexOf(".");
        if (dotIndex > 0) {
            extension = originalFilename.substring(dotIndex);
        }

        // 生成日期目录 (例如: 2024/12/01/)
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        String dateDir = sdf.format(new Date()) + "/";

        // 生成唯一文件名
        String fileName = UUID.randomUUID().toString().replace("-", "") + extension;

        // 完整的文件保存路径
        String fullPath = UPLOAD_ROOT_PATH + subDir + dateDir;
        File dir = new File(fullPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 保存文件
        Path filePath = Paths.get(fullPath + fileName);
        Files.write(filePath, file.getBytes());

        // 返回相对路径（用于保存到数据库）
        return "/" + subDir + dateDir + fileName;
    }

    /**
     * 删除文件
     *
     * @param relativePath 文件相对路径
     * @return 是否删除成功
     */
    public static boolean deleteFile(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return false;
        }

        String fullPath = UPLOAD_ROOT_PATH + relativePath.substring(1); // 去掉开头的 /
        File file = new File(fullPath);
        if (file.exists()) {
            return file.delete();
        }
        return false;
    }

    /**
     * 获取文件完整路径
     *
     * @param relativePath 文件相对路径
     * @return 文件完整路径
     */
    public static String getFullPath(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return "";
        }
        return UPLOAD_ROOT_PATH + relativePath.substring(1);
    }
}
