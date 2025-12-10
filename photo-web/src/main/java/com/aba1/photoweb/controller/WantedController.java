package com.aba1.photoweb.controller;

import com.aba1.entity.config.AppConfig;
import com.aba1.entity.constants.Constants;
import com.aba1.entity.enums.DateTimePatternEnum;
import com.aba1.entity.po.WantedImage;
import com.aba1.exception.BusinessException;
import com.aba1.entity.po.WantedInfo;
import com.aba1.entity.query.WantedInfoQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.entity.vo.WantedInfoVO;
import com.aba1.service.WantedImageService;
import com.aba1.service.WantedInfoService;
import com.aba1.utils.CopyTools;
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
 * 招募信息 Controller
 */
@RestController("wantedController")
@RequestMapping("/wanted")
public class WantedController extends ABaseController {

    @Resource
    private WantedInfoService wantedService;

    @Resource
    private WantedImageService wantedImageService;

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
            @RequestParam("wantedType") Integer wantedType,
            @RequestParam(value = "money", required = false, defaultValue = "0") double money,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "files", required = false) MultipartFile[] files) throws IOException {

        try {
            WantedInfo wanted = new WantedInfo();
            wanted.setTitle(title);
            wanted.setContent(content);
            wanted.setCategoryId(categoryId);
            wanted.setNeedType(needType);
            wanted.setWantedType(wantedType);
            wanted.setMoney(money > 0 ? money : 0);
            wanted.setTags(tags);
            wanted.setStatus(0);
            wanted.setUserId(getTokenUserInfoDto().getUserId());
            wanted.setIpAddress(getTokenUserInfoDto().getIpAddress());
            wanted.setCreateTime(new Date());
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
        } catch (BusinessException e) {
            // 捕获敏感词等业务异常，返回明确的错误信息
            return getBusinessErrorResponseVO(e, null);
        }
    }

    /**
     * 条件查询
     */
    @RequestMapping("/findListByParam")
    public ResponseVO findListByParam(WantedInfoQuery param) {

        PaginationResultVO<WantedInfoVO> paginationResultVO = wantedService.findListByPage(param);
        return getSuccessResponseVO(paginationResultVO);
    }

    /**
     * 根据wantedId查找招募
     */
    @RequestMapping("/findWantedInfoByWantedId")
    public ResponseVO findWantedInfoByWantedId(Integer wantedId) {
        WantedInfo wantedInfo = wantedService.getWantedInfoByWantedId(wantedId);
        WantedInfoVO wantedInfoVO = CopyTools.copy(wantedInfo, WantedInfoVO.class);
        List<WantedImage> wantedImageList = wantedImageService.getWantedImageListByWantedId(wantedId);
        wantedInfoVO.setWantedImagesPath(wantedImageList);

        return getSuccessResponseVO(wantedInfoVO);
    }

    /**
     * 根据wantedId修改招募
     */
    @RequestMapping("/updateWantedInfoByWantedId")
    @Transactional
    public ResponseVO updateWantedInfoByWantedId(
            WantedInfo bean,
            Integer wantedId,
            @RequestParam(value = "keepImageIds", required = false) List<Integer> keepImageIds,
            @RequestParam(value = "files", required = false) MultipartFile[] files) throws IOException {

        try {
            // 更新招募基本信息
            wantedService.updateWantedInfoByWantedId(bean, wantedId);

            // 获取当前所有图片
            List<WantedImage> currentImages = wantedImageService.getWantedImageListByWantedId(wantedId);

            // 删除未保留的图片
            for (WantedImage image : currentImages) {
                if (keepImageIds == null || !keepImageIds.contains(image.getImageId())) {
                    deleteUploadFile(image.getImagePath());
                    wantedImageService.deleteWantedImageByImageId(image.getImageId());
                }
            }

            // 添加新上传的图片
            if (files != null && files.length > 0) {
                List<String> newImagePaths = new ArrayList<>();
                for (MultipartFile file : files) {
                    String path = saveUploadFile(file);
                    newImagePaths.add(path);
                }

                wantedService.addWantedImages(wantedId, newImagePaths);
            }

            return getSuccessResponseVO(null);
        } catch (BusinessException e) {
            // 捕获敏感词等业务异常，返回明确的错误信息
            return getBusinessErrorResponseVO(e, null);
        }
    }

    /**
     * 根据wantedId删除招募
     */
    @RequestMapping("/deleteWantedInfoByWantedId")
    @Transactional
    public ResponseVO deleteWantedInfoByWantedId(Integer wantedId) {
        // 删除图片
        List<WantedImage> images = wantedImageService.getWantedImageListByWantedId(wantedId);
        for (WantedImage image : images) {
            deleteUploadFile(image.getImagePath());
            wantedImageService.deleteWantedImageByImageId(image.getImageId());
        }
        // 删除招募
        wantedService.deleteWantedInfoByWantedId(wantedId);
        return getSuccessResponseVO(null);
    }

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
