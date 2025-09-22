package com.aba1.entity.po;

import java.io.Serializable;


/**
 *
 */
public class PostImage implements Serializable {


    /**
     *
     */
    private Integer imageId;

    /**
     *
     */
    private Integer postId;

    /**
     *
     */
    private String imagePath;

    public Integer getImageId() {
        return this.imageId;
    }

    public void setImageId(Integer imageId) {
        this.imageId = imageId;
    }

    public Integer getPostId() {
        return this.postId;
    }

    public void setPostId(Integer postId) {
        this.postId = postId;
    }

    public String getImagePath() {
        return this.imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    @Override
    public String toString() {
        return "imageId:" + (imageId == null ? "空" : imageId) + "，postId:" + (postId == null ? "空" : postId) + "，imagePath:" + (imagePath == null ? "空" : imagePath);
    }
}
