package com.aba1.photoweb.controller;

import com.aba1.entity.config.AppConfig;
import com.aba1.entity.constants.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;

@RestController
@RequestMapping("/file")
@Slf4j
public class FileController extends ABaseController {

    @Resource
    private AppConfig appConfig;

    /**
     * 获取图片路径（路径参数方式）
     * 支持格式：/file/getResource/image/post/202510/xxx.png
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
                readFile(response, sourceName);
            }
        } catch (Exception e) {
            log.error("获取图片路径异常", e);
        }
    }

    /**
     * 获取图片路径（查询参数方式，兼容旧接口）
     * 支持格式：/file/getResource?sourceName=image/post/202510/xxx.png
     */
    @RequestMapping(value = "/getResource", params = "sourceName")
    public void getImagePath(HttpServletResponse response, @RequestParam("sourceName") @NotEmpty String sourceName) {
        readFile(response, sourceName);
    }

    protected void readFile(HttpServletResponse response, String filePath) {
        File file = new File(appConfig.getProjectFolder() + Constants.FILE_FOLDER + filePath);
        if (!file.exists()) {
            return;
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
