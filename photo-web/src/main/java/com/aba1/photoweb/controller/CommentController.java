package com.aba1.photoweb.controller;

import com.aba1.entity.dto.TokenUserInfoDto;
import com.aba1.entity.po.CommentInfo;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.CommentInfoService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

@RestController
@RequestMapping("/comment")
public class CommentController extends ABaseController {

    @Resource
    private CommentInfoService commentInfoService;

    /**
     * 发布评论
     */
    @RequestMapping("/postComment")
    public ResponseVO PostComment(@NotEmpty String postId,
                                  Integer replyCommentId,
                                  @NotEmpty @Size(max = 500) String content,
                                  @Size(max = 50) String imgPath) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        //todo 似乎与个人信息还有关联
        CommentInfo commentInfo = new CommentInfo();
        commentInfoService.postComment(commentInfo, replyCommentId);
        return getSuccessResponseVO(commentInfo);
    }
}
