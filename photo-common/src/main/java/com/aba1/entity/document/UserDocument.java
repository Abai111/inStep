package com.aba1.entity.document;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.io.Serializable;

/**
 * 用户ES文档
 */
@Data
@Document(indexName = "user_index")
public class UserDocument implements Serializable {

    @Id
    private Integer userId;

    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String nickName;

    @Field(type = FieldType.Keyword)
    private String avatar;

    @Field(type = FieldType.Integer)
    private Integer sex;

    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String personIntroduction;

    @Field(type = FieldType.Integer)
    private Integer identify;
}
