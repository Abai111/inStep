package com.aba1.entity.po;

import java.io.Serializable;


/**
 *
 */
public class WantedImage implements Serializable {


    /**
     *
     */
    private Integer imageId;

    /**
     *
     */
    private Integer wantedId;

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

    public Integer getWantedId() {
        return this.wantedId;
    }

    public void setWantedId(Integer wantedId) {
        this.wantedId = wantedId;
    }

    public String getImagePath() {
        return this.imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    @Override
    public String toString() {
        return "imageId:" + (imageId == null ? "空" : imageId) + "，wantedId:" + (wantedId == null ? "空" : wantedId) + "，imagePath:" + (imagePath == null ? "空" : imagePath);
    }
}
