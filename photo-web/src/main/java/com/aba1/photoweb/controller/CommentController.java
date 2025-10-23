package com.aba1.photoweb.controller;

import com.aba1.entity.dto.TokenUserInfoDto;
import com.aba1.entity.enums.UserActionTypeEnum;
import com.aba1.entity.po.CommentInfo;
import com.aba1.entity.po.PostInfo;
import com.aba1.entity.po.UserAction;
import com.aba1.entity.query.CommentInfoQuery;
import com.aba1.entity.query.UserActionQuery;
import com.aba1.entity.vo.CommentInfoResultVO;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.CommentInfoService;
import com.aba1.service.PostInfoService;
import com.aba1.service.UserActionService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 评论相关接口
 */
@RestController
@RequestMapping("/comment")
public class CommentController extends ABaseController {

    @Resource
    private CommentInfoService commentInfoService;

    @Resource
    private PostInfoService postInfoService;

    @Resource
    private UserActionService userActionService;

    /**
     * 发布评论
     */
    @RequestMapping("/postComment")
    public ResponseVO PostComment(@NotEmpty Integer postId,
                                  Integer replyCommentId,
                                  @NotEmpty @Size(max = 500) String content,
                                  @Size(max = 50) String imgPath) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        CommentInfo commentInfo = new CommentInfo();
        commentInfo.setNickName(tokenUserInfoDto.getNickName());
        commentInfo.setAvatar(tokenUserInfoDto.getAvatar());
        commentInfo.setPostId(postId);
        commentInfo.setUserId(tokenUserInfoDto.getUserId());
        commentInfo.setContent(content);
        commentInfo.setLikeCount(0);
        commentInfo.setHateCount(0);
        commentInfo.setHeat(BigDecimal.ZERO);
        commentInfo.setImage(imgPath);
        commentInfoService.postComment(commentInfo, replyCommentId);
        return getSuccessResponseVO(commentInfo);
    }

    /**
     * 载入评论
     */
    @RequestMapping("/loadComment")
    public ResponseVO loadComment(@NotEmpty Integer postId, Integer pageNo, Integer orderType) {
        PostInfo postInfo = postInfoService.getPostInfoByPostId(postId);
        CommentInfoQuery commentInfoQuery = new CommentInfoQuery();
        commentInfoQuery.setPostId(postId);
        commentInfoQuery.setPageNo(pageNo);
        commentInfoQuery.setLoadChildComment(true);
        String orderBy = orderType == null || orderType == 0 ? "heat desc" : "post_time asc";
        commentInfoQuery.setOrderBy(orderBy);
        PaginationResultVO<CommentInfo> commentListByPage = commentInfoService.findListByPage(commentInfoQuery);
        CommentInfoResultVO resultVO = new CommentInfoResultVO();
        resultVO.setCommentData(commentListByPage);
        List<UserAction> userActionList = new ArrayList<>();
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        if (tokenUserInfoDto != null) {
            UserActionQuery userActionQuery = new UserActionQuery();
            userActionQuery.setUserId(String.valueOf(tokenUserInfoDto.getUserId()));
            userActionQuery.setPostId(String.valueOf(postId));
            userActionQuery.setActionTypeArray(new Integer[]{UserActionTypeEnum.COMMENT_LIKE.getType(), UserActionTypeEnum.COMMENT_HATE.getType()});
            userActionList = userActionService.findListByParam(userActionQuery);
        }
        resultVO.setUserActionList(userActionList);
        return getSuccessResponseVO(resultVO);
    }

    /**
     * 删除评论
     */
    @RequestMapping("/deleteComment")
    public ResponseVO deleteComment(@NotEmpty Integer commentId) {
        commentInfoService.deleteComment(commentId, String.valueOf(getTokenUserInfoDto().getUserId()));
        return getSuccessResponseVO(null);
    }

    /**
     * 加载更多子评论
     */
    @RequestMapping("/loadMoreChildComments")
    public ResponseVO loadMoreChildComments(@NotEmpty Integer commentId, Integer pageNo, Integer loadCount) {
        List<CommentInfo> childComments = commentInfoService.loadMoreChildComments(commentId, pageNo, loadCount);
        return getSuccessResponseVO(childComments);
    }
}
