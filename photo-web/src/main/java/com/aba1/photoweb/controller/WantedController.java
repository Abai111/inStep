package com.aba1.photoweb.controller;

import com.aba1.entity.config.AppConfig;
import com.aba1.entity.constants.Constants;
import com.aba1.entity.enums.DateTimePatternEnum;
import com.aba1.entity.po.WantedInfo;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.WantedInfoService;
import com.aba1.utils.DateUtil;
import com.aba1.utils.StringTools;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 帖子表 Controller
 */
@RestController("wantedController")
@RequestMapping("/wanted")
public class WantedController extends ABaseController {

    @Resource
    private WantedInfoService wantedService;

    @Resource
    private AppConfig appConfig;

    /**
     * 新增招募
     */
    @RequestMapping("/add")
    @Transactional
    public ResponseVO add(
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("categoryId") Integer categoryId,
            @RequestParam("needType") Integer needType,
            @RequestParam("wantType") Integer wantedType,
            MultipartFile[] files) throws IOException {

        WantedInfo wanted = new WantedInfo();
        wanted.setTitle(title);
        wanted.setContent(content);
        wanted.setCategoryId(categoryId);
        wanted.setNeedType(needType);
        wanted.setWantedType(wantedType);
        wanted.setUserId(getTokenUserInfoDto().getUserId());
        wanted.setIpAddress(getTokenUserInfoDto().getIpAddress());
        wantedService.check(wanted, files);
        wantedService.add(wanted);
        Integer newWantedId = wanted.getWantedId();

        if (files != null && files.length > 0) {
            List<String> imagePaths = new ArrayList<>();
            for (MultipartFile file : files) {
                String path = saveUploadFile(file);
                imagePaths.add(path);
            }

            wantedService.addWantedImages(newWantedId, imagePaths);
        }

        return getSuccessResponseVO(null);
    }
    //TODO 删改查


    /**
     * 保存招募图片
     */
    private String saveUploadFile(MultipartFile file) throws IOException {
        String month = DateUtil.format(new Date(), DateTimePatternEnum.YYYYMM.getPattern());
        String folder = appConfig.getProjectFolder() + Constants.FILE_FOLDER + Constants.FILE_IMAGE_WANTED + month;
        File folderFile = new File(folder);
        if (!folderFile.exists()) {
            folderFile.mkdirs();
        }
        String fileName = file.getOriginalFilename();
        String fileSuffix = fileName.substring(fileName.lastIndexOf("."));
        String realFileName = StringTools.getRandomString(Constants.LENGTH_30) + fileSuffix;
        String filePath = folder + "/" + realFileName;
        file.transferTo(new File(filePath));
        return Constants.FILE_IMAGE_WANTED + month + "/" + realFileName;
    }

    /**
     * 删除招募图片
     */
    private void deleteUploadFile(String filePath) {
        String realFilePath = appConfig.getProjectFolder() + Constants.FILE_FOLDER + filePath;
        File fileToDelete = new File(realFilePath);
        if (fileToDelete.exists()) {
            fileToDelete.delete();
        }
    }
}
