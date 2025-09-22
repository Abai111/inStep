package com.aba1.entity.query;


/**
 * 参数
 */
public class PostImageQuery extends BaseParam {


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

    private String imagePathFuzzy;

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

    public String getImagePathFuzzy() {
        return this.imagePathFuzzy;
    }

    public void setImagePathFuzzy(String imagePathFuzzy) {
        this.imagePathFuzzy = imagePathFuzzy;
    }

}
