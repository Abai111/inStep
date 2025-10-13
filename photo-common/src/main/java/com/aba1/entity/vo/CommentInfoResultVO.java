package com.aba1.entity.vo;

import com.aba1.entity.po.CommentInfo;
import com.aba1.entity.po.UserAction;
import lombok.Data;

import java.util.List;

@Data
public class CommentInfoResultVO {
    private PaginationResultVO<CommentInfo> commentData;
    private List<UserAction> userActionList;
}
