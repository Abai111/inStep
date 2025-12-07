package com.aba1.entity.po;

import java.io.Serializable;


/**
 * 分类表
 */
public class CategoryInfo implements Serializable {


    /**
     * 分类id
     */
    private Integer categoryId;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 分类图片路径
     */
    private String imagePath;

    public Integer getCategoryId() {
        return this.categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    @Override
    public String toString() {
        return "分类id:" + (categoryId == null ? "空" : categoryId) + "，分类名称:" + (name == null ? "空" : name) + "，分类图片路径:" + (imagePath == null ? "空" : imagePath);
    }
}
