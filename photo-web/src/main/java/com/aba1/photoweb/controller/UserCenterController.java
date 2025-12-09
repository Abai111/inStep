package com.aba1.photoweb.controller;

import com.aba1.component.EsSearchComponent;
import com.aba1.component.RedisComponent;
import com.aba1.entity.config.AppConfig;
import com.aba1.entity.dto.TokenUserInfoDto;
import com.aba1.entity.po.PostImage;
import com.aba1.entity.po.UserInfo;
import com.aba1.entity.po.WantedImage;
import com.aba1.entity.query.PostInfoQuery;
import com.aba1.entity.query.UserActionQuery;
import com.aba1.entity.query.UserFocusQuery;
import com.aba1.entity.query.WantedInfoQuery;
import com.aba1.entity.vo.*;
import com.aba1.exception.BusinessException;
import com.aba1.service.*;
import com.aba1.utils.StringTools;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户中心
 */
@RestController
@RequestMapping("/UserCenter")
public class UserCenterController extends ABaseController {

    @Resource
    private AppConfig appConfig;

    @Resource
    private EsSearchComponent esSearchComponent;



    @Resource
    private RedisComponent redisComponent;

    @Resource
    private UserFocusService userFocusService;

    @Resource
    private UserInfoService userInfoService;

    @Resource
    private UserActionService userActionService;

    @Resource
    private PostInfoService postInfoService;

    @Resource
    private WantedInfoService wantedInfoService;

    /**
     * 加载用户信息
     */
    @RequestMapping("/getUserInfo")
    public ResponseVO getUserInfo(@RequestParam("userId") Integer userId) {
        UserInfo userInfo = userInfoService.getUserInfoByUserId(userId);
        if (userInfo == null) {
            return getBusinessErrorResponseVO(new BusinessException("用户不存在"), null);
        }
        // 清空密码等敏感信息
        userInfo.setPassword(null);

        // 关注数
        UserFocusQuery focusQuery = new UserFocusQuery();
        focusQuery.setUserId(String.valueOf(userId));
        Integer focusCount = userFocusService.findCountByParam(focusQuery);

        // 粉丝数
        UserFocusQuery fansQuery = new UserFocusQuery();
        fansQuery.setFocusUserId(String.valueOf(userId));
        Integer fansCount = userFocusService.findCountByParam(fansQuery);

        // 收藏数 (我收藏的)
        UserActionQuery collectionQuery = new UserActionQuery();
        collectionQuery.setUserId(String.valueOf(userId));
        collectionQuery.setActionType(3); // 3: Post Collect
        Integer collectionCount = userActionService.findCountByParam(collectionQuery);

        // 获赞数 (我收到的赞)
        UserActionQuery receivedLikesQuery = new UserActionQuery();
        receivedLikesQuery.setPostUserId(String.valueOf(userId));
        receivedLikesQuery.setActionType(2); // 2: Post Like
        Integer receivedLikesCount = userActionService.findCountByParam(receivedLikesQuery);

        // 获收藏数 (我收到的收藏)
        UserActionQuery receivedCollectionsQuery = new UserActionQuery();
        receivedCollectionsQuery.setPostUserId(String.valueOf(userId));
        receivedCollectionsQuery.setActionType(3); // 3: Post Collect
        Integer receivedCollectionsCount = userActionService.findCountByParam(receivedCollectionsQuery);

        Map<String, Object> result = new HashMap<>();
        result.put("userInfo", userInfo);
        result.put("focusCount", focusCount);
        result.put("fansCount", fansCount);
        result.put("collectionCount", collectionCount);
        result.put("receivedLikesCount", receivedLikesCount);
        result.put("receivedCollectionsCount", receivedCollectionsCount);

        return getSuccessResponseVO(result);
    }

    /**
     * 修改用户信息
     */
    @RequestMapping("/updateUserInfo")
    public ResponseVO updateUserInfo(@RequestBody UserInfo bean) throws IOException {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        if (tokenUserInfoDto == null) {
            return getBusinessErrorResponseVO(new BusinessException("未登录"), null);
        }
        userInfoService.updateUserInfoByUserId(bean, tokenUserInfoDto.getUserId());

        tokenUserInfoDto.setNickName(bean.getNickName());
        tokenUserInfoDto.setAvatar(bean.getAvatar());
        bean.setUserId(tokenUserInfoDto.getUserId());
        redisComponent.updateTokenUserInfoDto(tokenUserInfoDto);

        esSearchComponent.syncUserToEs(bean);

        return getSuccessResponseVO(null);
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
        Integer status = userFocusService.getFocusStatus(String.valueOf(getTokenUserInfoDto().getUserId()), focusUserId);
        return getSuccessResponseVO(status);
    }


    /**
     * 加载关注列表
     */
    @RequestMapping("/loadFocusList")
    public ResponseVO loadFocusList(String userId, String nickName, Integer pageNo, Integer pageSize) {
        String currentUserId = null;
        if (getTokenUserInfoDto() != null) {
            currentUserId = String.valueOf(getTokenUserInfoDto().getUserId());
        }
        if (StringTools.isEmpty(userId)) {
            if (currentUserId != null) {
                userId = currentUserId;
            } else {
                return getBusinessErrorResponseVO(new BusinessException("UserId不能为空"), null);
            }
        }
        return getSuccessResponseVO(userFocusService.loadFocusList(userId, nickName, pageNo, pageSize, currentUserId));
    }


    /**
     * 加载粉丝列表
     */
    @RequestMapping("/loadFansList")
    public ResponseVO loadFansList(String userId, String nickName, Integer pageNo, Integer pageSize) {
        String currentUserId = null;
        if (getTokenUserInfoDto() != null) {
            currentUserId = String.valueOf(getTokenUserInfoDto().getUserId());
        }
        if (StringTools.isEmpty(userId)) {
            if (currentUserId != null) {
                userId = currentUserId;
            } else {
                return getBusinessErrorResponseVO(new BusinessException("UserId不能为空"), null);
            }
        }
        return getSuccessResponseVO(userFocusService.loadFansList(userId, nickName, pageNo, pageSize, currentUserId));
    }


    /**
     * 加载收藏列表
     */
    @RequestMapping("/loadUserCollection")
    public ResponseVO loadUserCollection(String userId, Integer pageNo, Integer pageSize) {
        if (StringTools.isEmpty(userId)) {
            if (getTokenUserInfoDto() != null) {
                userId = String.valueOf(getTokenUserInfoDto().getUserId());
            } else {
                return getBusinessErrorResponseVO(new BusinessException("UserId不能为空"), null);
            }
        }
        return getSuccessResponseVO(postInfoService.findUserCollection(userId, pageNo, pageSize));
    }

    /**
     * 加载用户内容列表（动态+招募统一分页）
     *
     * @param userId   用户ID
     * @param type     内容类型：all-全部，dynamic-动态，wanted-招募
     * @param pageNo   页码
     * @param pageSize 每页数量
     */
    @RequestMapping("/loadUserContentList")
    public ResponseVO loadUserContentList(
            @RequestParam(value = "userId", required = false) Integer userId,
            @RequestParam(value = "type", defaultValue = "all") String type,
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {

        // 如果未传userId，使用当前登录用户
        if (userId == null) {
            TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
            if (tokenUserInfoDto != null) {
                userId = tokenUserInfoDto.getUserId();
            } else {
                return getBusinessErrorResponseVO(new BusinessException("UserId不能为空"), null);
            }
        }

        List<UserContentVO> allItems = new ArrayList<>();

        // 根据类型查询数据
        if ("dynamic".equals(type)) {
            // 只查动态
            PostInfoQuery postQuery = new PostInfoQuery();
            postQuery.setUserId(userId);
            List<PostInfoVO> posts = postInfoService.findListByPage(postQuery).getList();
            for (PostInfoVO p : posts) {
                allItems.add(convertPostToContent(p));
            }
        } else if ("wanted".equals(type)) {
            // 只查招募，按创建时间降序
            WantedInfoQuery wantedQuery = new WantedInfoQuery();
            wantedQuery.setUserId(userId);
            wantedQuery.setOrderBy("w.create_time desc");
            List<WantedInfoVO> wanteds = wantedInfoService.findListByPage(wantedQuery).getList();
            for (WantedInfoVO w : wanteds) {
                allItems.add(convertWantedToContent(w));
            }
        } else {
            // 查全部：先获取所有动态和招募，再合并排序
            PostInfoQuery postQuery = new PostInfoQuery();
            postQuery.setUserId(userId);
            postQuery.setPageNo(1);
            postQuery.setPageSize(1000); // 获取全部
            List<PostInfoVO> posts = postInfoService.findListByPage(postQuery).getList();

            WantedInfoQuery wantedQuery = new WantedInfoQuery();
            wantedQuery.setUserId(userId);
            wantedQuery.setPageNo(1);
            wantedQuery.setPageSize(1000); // 获取全部
            List<WantedInfoVO> wanteds = wantedInfoService.findListByPage(wantedQuery).getList();

            for (PostInfoVO p : posts) {
                allItems.add(convertPostToContent(p));
            }
            for (WantedInfoVO w : wanteds) {
                allItems.add(convertWantedToContent(w));
            }

            // 按创建时间降序排序（招募没有时间则按ID降序）
            allItems.sort((a, b) -> {
                // 优先按时间排序
                if (a.getCreateTime() != null && b.getCreateTime() != null) {
                    return b.getCreateTime().compareTo(a.getCreateTime());
                }
                // 如果一个有时间一个没有，有时间的排前面
                if (a.getCreateTime() != null) return -1;
                if (b.getCreateTime() != null) return 1;
                // 都没有时间，按ID降序
                return b.getId().compareTo(a.getId());
            });
        }

        // 手动分页
        int totalCount = allItems.size();
        int pageTotal = (int) Math.ceil((double) totalCount / pageSize);
        int fromIndex = (pageNo - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, totalCount);

        List<UserContentVO> pageList;
        if (fromIndex >= totalCount) {
            pageList = new ArrayList<>();
        } else {
            pageList = allItems.subList(fromIndex, toIndex);
        }

        PaginationResultVO<UserContentVO> result = new PaginationResultVO<>(
                totalCount, pageSize, pageNo, pageTotal, pageList
        );

        return getSuccessResponseVO(result);
    }

    /**
     * 将动态转换为统一内容VO
     */
    private UserContentVO convertPostToContent(PostInfoVO post) {
        UserContentVO vo = new UserContentVO();
        vo.setId(post.getPostId());
        vo.setType("dynamic");
        vo.setUserId(post.getUserId());
        vo.setTitle(post.getTitle());
        vo.setContent(post.getContent());
        vo.setCategoryId(post.getCategoryId());
        vo.setCreateTime(post.getPostTime());
        vo.setLikeCount(post.getLikeCount());
        vo.setCommentCount(post.getCommentCount());
        vo.setViewCount(0);
        // 封面图片
        List<PostImage> images = post.getImagePath();
        if (images != null && !images.isEmpty()) {
            vo.setImage(images.get(0).getImagePath());
        }
        return vo;
    }

    /**
     * 将招募转换为统一内容VO
     */
    private UserContentVO convertWantedToContent(WantedInfoVO wanted) {
        UserContentVO vo = new UserContentVO();
        vo.setId(wanted.getWantedId());
        vo.setType("wanted");
        vo.setUserId(wanted.getUserId());
        vo.setTitle(wanted.getTitle());
        vo.setContent(wanted.getContent());
        vo.setCategoryId(wanted.getCategoryId());
        vo.setCreateTime(wanted.getCreateTime());
        vo.setLikeCount(0);
        vo.setCommentCount(0);
        vo.setViewCount(0);
        // 封面图片
        List<WantedImage> images = wanted.getWantedImagesPath();
        if (images != null && !images.isEmpty()) {
            vo.setImage(images.get(0).getImagePath());
        }
        return vo;
    }

}
