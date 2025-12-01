package com.aba1.photoweb.utils;

import com.aba1.entity.config.AppConfig;
import com.aba1.entity.constants.Constants;
import com.aba1.entity.enums.DateTimePatternEnum;
import com.aba1.utils.DateUtil;
import com.aba1.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.Date;

/**
 * 文件上传工具类
 */
@Component
@Slf4j
public class FileUploadUtil {

    @Resource
    private AppConfig appConfig;

    /**
     * 上传底片
     *
     * @param file 文件
     * @return 文件相对路径
     */
    public String uploadPhotoInit(MultipartFile file) throws IOException {
        return uploadFile(file, Constants.FILE_IMAGE_PHOTO_INIT);
    }

    /**
     * 上传成片
     *
     * @param file 文件
     * @return 文件相对路径
     */
    public String uploadPhotoFinal(MultipartFile file) throws IOException {
        return uploadFile(file, Constants.FILE_IMAGE_PHOTO_FINAL);
    }

    /**
     * 通用文件上传方法
     *
     * @param file   文件
     * @param subDir 子目录（如 Constants.FILE_IMAGE_PHOTO_INIT）
     * @return 文件相对路径
     */
    public String uploadFile(MultipartFile file, String subDir) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("文件为空");
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new IOException("文件名为空");
        }

        // 获取文件后缀
        String fileSuffix = fileName.substring(fileName.lastIndexOf("."));

        // 生成日期目录（yyyyMM格式，与FileController一致）
        String month = DateUtil.format(new Date(), DateTimePatternEnum.YYYYMM.getPattern());

        // 构建文件夹路径
        String folder = appConfig.getProjectFolder() + Constants.FILE_FOLDER + subDir + month;
        File folderFile = new File(folder);
        if (!folderFile.exists()) {
            folderFile.mkdirs();
        }

        // 生成随机文件名
        String realFileName = StringTools.getRandomString(Constants.LENGTH_30) + fileSuffix;
        String filePath = folder + "/" + realFileName;

        // 保存文件
        file.transferTo(new File(filePath));

        // 返回相对路径（用于保存到数据库和访问）
        return subDir + month + "/" + realFileName;
    }

    /**
     * 删除文件
     *
     * @param relativePath 文件相对路径
     * @return 是否删除成功
     */
    public boolean deleteFile(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return false;
        }

        String fullPath = appConfig.getProjectFolder() + Constants.FILE_FOLDER + relativePath;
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
    public String getFullPath(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return "";
        }
        return appConfig.getProjectFolder() + Constants.FILE_FOLDER + relativePath;
    }
}
