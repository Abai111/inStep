package com.aba1.photoadmin.controller;

import com.aba1.entity.config.AppConfig;
import com.aba1.entity.constants.Constants;
import com.aba1.entity.enums.DateTimePatternEnum;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.utils.DateUtil;
import com.aba1.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.util.Date;

@RestController
@RequestMapping("/file")
@Slf4j
public class FileController extends ABaseController {

    @Resource
    private AppConfig appConfig;

    /**
     * 上传文件
     */
    @RequestMapping("/upload")
    public ResponseVO upload(MultipartFile file, String type) {
        if (file == null) {
            return getSuccessResponseVO(null);
        }
        try {
            String month = DateUtil.format(new Date(), DateTimePatternEnum.YYYYMM.getPattern());

            String fileFolder = Constants.FILE_IMAGE_AVATAR;
            if ("category".equals(type)) {
                fileFolder = "image/category/";
            }

            String folder = appConfig.getProjectFolder() + Constants.FILE_FOLDER + fileFolder + month;
            File folderFile = new File(folder);
            if (!folderFile.exists()) {
                folderFile.mkdirs();
            }
            String fileName = file.getOriginalFilename();
            String fileSuffix = fileName.substring(fileName.lastIndexOf("."));
            String realFileName = StringTools.getRandomString(Constants.LENGTH_30) + fileSuffix;
            String filePath = folder + "/" + realFileName;

            log.info("上传文件 - 类型: {}, 完整路径: {}", type, filePath);

            file.transferTo(new File(filePath));

            String relativePath = fileFolder + month + "/" + realFileName;
            log.info("上传成功 - 返回相对路径: {}", relativePath);

            return getSuccessResponseVO(relativePath);
        } catch (Exception e) {
            log.error("上传文件失败", e);
            return getBusinessErrorResponseVO(null, "上传失败");
        }
    }

    /**
     * 获取图片路径（路径参数方式）
     */
    @RequestMapping("/getResource/**")
    public void getImagePathByPath(HttpServletRequest request, HttpServletResponse response) {
        try {
            String requestURI = request.getRequestURI();
            // 提取 /getResource/ 之后的路径部分
            int index = requestURI.indexOf("/getResource/");
            if (index != -1) {
                String sourceName = requestURI.substring(index + "/getResource/".length());
                // URL解码
                sourceName = java.net.URLDecoder.decode(sourceName, "UTF-8");
                log.info("读取图片路径: {}", sourceName);
                readFile(response, sourceName);
            }
        } catch (Exception e) {
            log.error("获取图片路径异常", e);
        }
    }

    /**
     * 获取图片路径（查询参数方式）
     */
    @RequestMapping(value = "/getResource", params = "sourceName")
    public void getImagePath(HttpServletResponse response, @RequestParam("sourceName") @NotEmpty String sourceName) {
        log.info("读取图片路径(Query): {}", sourceName);
        readFile(response, sourceName);
    }

    protected void readFile(HttpServletResponse response, String filePath) {
        File file = new File(appConfig.getProjectFolder() + Constants.FILE_FOLDER + filePath);
        if (!file.exists()) {
            log.warn("文件不存在: {}", file.getAbsolutePath());
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // 禁止缓存，防止开发期间出现 304 问题
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // 设置 Content-Type
        String fileName = file.getName();
        String suffix = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        switch (suffix) {
            case "jpg":
            case "jpeg":
                response.setContentType("image/jpeg");
                break;
            case "png":
                response.setContentType("image/png");
                break;
            case "gif":
                response.setContentType("image/gif");
                break;
            default:
                response.setContentType("application/octet-stream");
        }

        try (OutputStream out = response.getOutputStream(); FileInputStream in = new FileInputStream(file)) {
            byte[] byteData = new byte[1024];
            int len = 0;
            while ((len = in.read(byteData)) != -1) {
                out.write(byteData, 0, len);
            }
            out.flush();
        } catch (Exception e) {
            log.error("读取文件异常", e);
        }
    }
}
