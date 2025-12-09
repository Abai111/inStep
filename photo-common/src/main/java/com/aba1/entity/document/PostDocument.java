package com.aba1.entity.document;

import com.aba1.entity.po.PostImage;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class PostDocument implements Serializable {

    private Integer postId;
    private Integer userId;
    private String title;
    private String tags;
    private String content;
    private Integer categoryId;
    private Date postTime;
    private Integer likeCount;
    private Integer commentCount;
    private String avatar;
    private String nickName;
    private String categoryName;
    private List<PostImage> imagePath;
}
