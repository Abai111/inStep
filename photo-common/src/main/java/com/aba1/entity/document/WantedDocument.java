package com.aba1.entity.document;

import com.aba1.entity.po.WantedImage;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class WantedDocument implements Serializable {

    private Integer wantedId;
    private Integer userId;
    private String title;
    private String tags;
    private String content;
    private Integer categoryId;
    private Integer needType;
    private Integer wantedType;
    private Integer status;
    private Double money;
    private Date createTime;
    private String avatar;
    private String nickName;
    private String categoryName;
    private List<WantedImage> imagePath;
}
