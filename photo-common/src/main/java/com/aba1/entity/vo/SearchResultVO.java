package com.aba1.entity.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 搜索结果VO
 */
@Data
public class SearchResultVO implements Serializable {
    
    private List<?> posts;
    
    private List<?> wanteds;
    
    private List<?> users;
    
    private Integer totalCount;
}
