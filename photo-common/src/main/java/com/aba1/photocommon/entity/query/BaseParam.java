package com.aba1.photocommon.entity.query;


public class BaseParam {
    private com.aba1.photocommon.entity.query.SimplePage simplePage;
    private Integer pageNo;
    private Integer pageSize;
    private String orderBy;

    public com.aba1.photocommon.entity.query.SimplePage getSimplePage() {
        return simplePage;
    }

    public void setSimplePage(com.aba1.photocommon.entity.query.SimplePage simplePage) {
        this.simplePage = simplePage;
    }

    public Integer getPageNo() {
        return pageNo;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNo = pageNo;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public String getOrderBy() {
        return this.orderBy;
    }

    public void setOrderBy(String orderBy) {
        this.orderBy = orderBy;
    }
}
