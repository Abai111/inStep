package com.aba1.photoweb.controller;

import com.aba1.component.RedisComponent;
import com.aba1.entity.config.AppConfig;
import com.aba1.entity.constants.Constants;
import com.aba1.entity.dto.TokenUserInfoDto;
import com.aba1.entity.enums.DateTimePatternEnum;
import com.aba1.entity.enums.UserActionTypeEnum;
import com.aba1.exception.BusinessException;
import com.aba1.entity.po.PostImage;
import com.aba1.entity.po.PostInfo;
import com.aba1.entity.po.UserAction;
import com.aba1.entity.query.PostInfoQuery;
import com.aba1.entity.query.UserActionQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.entity.vo.PostInfoResultVO;
import com.aba1.entity.vo.PostInfoVO;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.PostImageService;
import com.aba1.service.PostInfoService;
import com.aba1.service.UserActionService;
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
 * 帖子表 Controller
 */
@RestController("postInfoController")
@RequestMapping("/postInfo")
public class PostInfoController extends ABaseController {

    @Resource
    private AppConfig appConfig;

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private PostInfoService postInfoService;

    @Resource
    private PostImageService postImageService;

    @Resource
    private UserActionService userActionService;

    /**
     * 分页条件查询帖子列表
     */
    @RequestMapping("/findListByParam")
    public ResponseVO findListByParam(PostInfoQuery query) {
        PaginationResultVO<PostInfoVO> paginationResultVO = postInfoService.findListByPage(query);
        return getSuccessResponseVO(paginationResultVO);
    }

    /**
     * 关注用户帖子列表
     */
    @RequestMapping("/findFollowPostList")
    public ResponseVO findFollowPostList(PostInfoQuery query) {
        PaginationResultVO<PostInfoVO> paginationResultVO = postInfoService.findFollowPostList(getTokenUserInfoDto().getUserId(), query);
        return getSuccessResponseVO(paginationResultVO);
    }

    /**
     * 根据PostId查询对象
     */
    @RequestMapping("/getPostInfoByPostId")
    public ResponseVO getPostInfoByPostId(Integer postId) {
        // 获取帖子基本信息
        PostInfo postInfo = postInfoService.getPostInfoByPostId(postId);
        // 获取关联图片路径
        List<PostImage> imageList = postImageService.getPostImageListByPostId(postId);
        //查找用户的行为数据
        List<UserAction> userActionList = new ArrayList<>();
        TokenUserInfoDto userInfoDto = getTokenUserInfoDto();
        if (userInfoDto != null) {
            UserActionQuery userActionQuery = new UserActionQuery();
            userActionQuery.setPostId(String.valueOf(postId));
            userActionQuery.setUserId(String.valueOf(userInfoDto.getUserId()));
            userActionQuery.setActionTypeArray(new Integer[]{UserActionTypeEnum.POST_LIKE.getType(), UserActionTypeEnum.POST_COLLECT.getType()});
            userActionList = userActionService.findListByParam(userActionQuery);
        }

        // 构造返回对象
        PostInfoVO postInfoVO = new PostInfoVO();
        CopyTools.copyProperties(postInfo, postInfoVO);
        postInfoVO.setImagePath(imageList);
        PostInfoResultVO result = new PostInfoResultVO();
        result.setPostInfoVO(postInfoVO);
        result.setUserActionList(userActionList);
        return getSuccessResponseVO(result);
    }

    /**
     * 根据PostId修改对象
     */
    @RequestMapping("/updatePostInfoByPostId")
    @Transactional
    public ResponseVO updatePostInfoByPostId(
            PostInfo bean,
            Integer postId,
            @RequestParam(value = "keepImageIds", required = false) List<Integer> keepImageIds,
            @RequestParam(value = "files", required = false) MultipartFile[] files) throws IOException {

        try {
            // 更新帖子基本信息
            postInfoService.updatePostInfoByPostId(bean, postId);

            // 获取当前所有图片
            List<PostImage> currentImages = postImageService.getPostImageListByPostId(postId);

            // 删除未保留的图片
            for (PostImage image : currentImages) {
                if (keepImageIds == null || !keepImageIds.contains(image.getImageId())) {
                    deleteUploadFile(image.getImagePath());
                    postImageService.deletePostImageByImageId(image.getImageId());
                }
            }

            // 添加新上传的图片
            if (files != null && files.length > 0) {
                List<String> newImagePaths = new ArrayList<>();
                for (MultipartFile file : files) {
                    String path = saveUploadFile(file);
                    newImagePaths.add(path);
                }
                postInfoService.addPostImages(postId, newImagePaths);
            }

            return getSuccessResponseVO(null);
        } catch (BusinessException e) {
            // 捕获敏感词等业务异常，返回明确的错误信息
            return getBusinessErrorResponseVO(e, null);
        }
    }

    /**
     * 根据PostId删除
     */
    @RequestMapping("/deletePostInfoByPostId")
    public ResponseVO deletePostInfoByPostId(Integer postId) {
        //删除储存的帖子图片
        List<PostImage> postImageList = postImageService.getPostImageListByPostId(postId);
        for (PostImage postImage : postImageList) {
            deleteUploadFile(postImage.getImagePath());
        }
        //删除帖子图片
        postImageService.deletePostImageByPostId(postId);
        //删除帖子
        postInfoService.deletePostInfoByPostId(postId);
        return getSuccessResponseVO(null);
    }


    /**
     * 创建帖子（支持多图上传）
     */
    @RequestMapping("/add")
    @Transactional
    public ResponseVO add(
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("categoryId") Integer categoryId,
            @RequestParam(value = "tags", required = false) String tags,
            MultipartFile[] files) throws IOException {

        try {
            PostInfo post = new PostInfo();
            post.setTitle(title);
            post.setContent(content);
            post.setCategoryId(categoryId);
            post.setTags(tags);
            post.setUserId(getTokenUserInfoDto().getUserId());
            post.setPostTime(new Date());
            post.setLikeCount(0);
            post.setCommentCount(0);
            post.setCollectCount(0);
            post.setIpAddress(getTokenUserInfoDto().getIpAddress());
            postInfoService.add(post);
            Integer newPostId = post.getPostId();

            if (files != null && files.length > 0) {
                List<String> imagePaths = new ArrayList<>();
                for (MultipartFile file : files) {
                    String path = saveUploadFile(file);
                    imagePaths.add(path);
                }

                postInfoService.addPostImages(newPostId, imagePaths);
            }

            return getSuccessResponseVO(null);
        } catch (BusinessException e) {
            // 捕获敏感词等业务异常，返回明确的错误信息
            return getBusinessErrorResponseVO(e, null);
        }
    }

    /**
     * 保存帖子图片
     */
    private String saveUploadFile(MultipartFile file) throws IOException {
        String month = DateUtil.format(new Date(), DateTimePatternEnum.YYYYMM.getPattern());
        String folder = appConfig.getProjectFolder() + Constants.FILE_FOLDER + Constants.FILE_IMAGE_POST + month;
        File folderFile = new File(folder);
        if (!folderFile.exists()) {
            folderFile.mkdirs();
        }
        String fileName = file.getOriginalFilename();
        String fileSuffix = fileName.substring(fileName.lastIndexOf("."));
        String realFileName = StringTools.getRandomString(Constants.LENGTH_30) + fileSuffix;
        String filePath = folder + "/" + realFileName;
        file.transferTo(new File(filePath));
        return Constants.FILE_IMAGE_POST + month + "/" + realFileName;
    }

    /**
     * 删除帖子图片
     */
    private void deleteUploadFile(String filePath) {
        String realFilePath = appConfig.getProjectFolder() + Constants.FILE_FOLDER + filePath;
        File fileToDelete = new File(realFilePath);
        if (fileToDelete.exists()) {
            fileToDelete.delete();
        }
    }
}