package com.aba1.photoweb.controller;

import com.aba1.entity.config.AppConfig;
import com.aba1.entity.constants.Constants;
import com.aba1.entity.enums.DateTimePatternEnum;
import com.aba1.entity.po.UserInfo;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.UserFocusService;
import com.aba1.service.UserInfoService;
import com.aba1.utils.DateUtil;
import com.aba1.utils.StringTools;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import java.io.File;
import java.io.IOException;
import java.util.Date;

/**
 * 用户中心
 */
@RestController
@RequestMapping("/UserCenter")
public class UserCenterController extends ABaseController {

    @Resource
    private AppConfig appConfig;

    @Resource
    private UserFocusService userFocusService;

    @Resource
    private UserInfoService userInfoService;

    /**
     * 加载用户信息
     */
    @RequestMapping("/getUserInfo")
    public ResponseVO getUserInfo(@NotEmpty Integer UserId) {
        return getSuccessResponseVO(null);
    }

    /**
     * 修改用户信息
     */
    @RequestMapping("/updateUserInfo")
    public ResponseVO updateUserInfo(@RequestBody UserInfo bean) throws IOException {
        userInfoService.updateUserInfoByUserId(bean, getTokenUserInfoDto().getUserId());
        //todo 用户信息更新之后应当同步更新redis信息

        return getSuccessResponseVO(null);
    }

    private String saveUploadFile(MultipartFile avatar) throws IOException {
        String month = DateUtil.format(new Date(), DateTimePatternEnum.YYYYMM.getPattern());
        String folder = appConfig.getProjectFolder() + Constants.FILE_FOLDER + Constants.FILE_IMAGE_AVATAR + month;
        File folderFile = new File(folder);
        if (!folderFile.exists()) {
            folderFile.mkdirs();
        }
        String fileName = avatar.getOriginalFilename();
        String fileSuffix = fileName.substring(fileName.lastIndexOf("."));
        String realFileName = StringTools.getRandomString(Constants.LENGTH_30) + fileSuffix;
        String filePath = folder + "/" + realFileName;
        avatar.transferTo(new File(filePath));
        return Constants.FILE_IMAGE_AVATAR + month + "/" + realFileName;
    }


    /**
     * 关注
     */
    @RequestMapping("/focus")
    public ResponseVO focus(@NotEmpty String focusUserId) {
        userFocusService.focusUser(String.valueOf(getTokenUserInfoDto().getUserId()), focusUserId);
        return getSuccessResponseVO(null);
    }


    /**
     * 取消关注
     */
    @RequestMapping("/cancelFocus")
    public ResponseVO cancelFocus(@NotEmpty String focusUserId) {
        userFocusService.cancelFocus(String.valueOf(getTokenUserInfoDto().getUserId()), focusUserId);
        return getSuccessResponseVO(null);
    }

    /**
     * 是否关注
     */
    @RequestMapping("/isFocus")
    public ResponseVO isFocus(@NotEmpty String focusUserId) {
        if (String.valueOf(getTokenUserInfoDto().getUserId()).equals(focusUserId)) {
            return getSuccessResponseVO(null);
        }
        Boolean isFocus = userFocusService.isFocus(String.valueOf(getTokenUserInfoDto().getUserId()), focusUserId);
        return getSuccessResponseVO(isFocus);
    }


    /**
     * 加载关注列表
     */
    @RequestMapping("/loadFocusList")
    public ResponseVO loadFocusList() {
        return getSuccessResponseVO(null);
    }


    /**
     * 加载粉丝列表
     */
    @RequestMapping("/loadFansList")
    public ResponseVO loadFansList() {
        return getSuccessResponseVO(null);
    }


    /**
     * 加载收藏列表
     */
    @RequestMapping("/loadUserCollection")
    public ResponseVO loadUserCollection() {
        return getSuccessResponseVO(null);
    }

}
