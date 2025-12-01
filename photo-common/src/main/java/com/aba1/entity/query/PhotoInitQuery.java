package com.aba1.entity.query;


/**
 * 参数
 */
public class PhotoInitQuery extends BaseParam {


    /**
     *
     */
    private Integer photoId;

    /**
     * 订单id
     */
    private Integer orderId;

    /**
     * 底片文件路径
     */
    private String filePath;

    /**
     * 是否被选中
     */
    private Integer isSelected;

    private String filePathFuzzy;

    public Integer getPhotoId() {
        return this.photoId;
    }

    public void setPhotoId(Integer photoId) {
        this.photoId = photoId;
    }

    public Integer getOrderId() {
        return this.orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Integer getIsSelected() {
        return this.isSelected;
    }

    public void setIsSelected(Integer isSelected) {
        this.isSelected = isSelected;
    }

    public String getFilePath() {
        return this.filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getFilePathFuzzy() {
        return this.filePathFuzzy;
    }

    public void setFilePathFuzzy(String filePathFuzzy) {
        this.filePathFuzzy = filePathFuzzy;
    }

}
