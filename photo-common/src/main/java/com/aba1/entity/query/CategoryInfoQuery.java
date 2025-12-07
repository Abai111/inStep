package com.aba1.entity.query;


/**
 * 分类表参数
 */
public class CategoryInfoQuery extends BaseParam {


    /**
     * 分类id
     */
    private Integer categoryId;

    /**
     * 分类名称
     */
    private String name;

    private String nameFuzzy;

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

    public String getNameFuzzy() {
        return this.nameFuzzy;
    }

    public void setNameFuzzy(String nameFuzzy) {
        this.nameFuzzy = nameFuzzy;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

}
