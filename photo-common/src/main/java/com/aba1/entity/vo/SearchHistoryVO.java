package com.aba1.entity.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 搜索历史VO
 */
@Data
public class SearchHistoryVO implements Serializable {
    
    private String keyword;
    
    private Date searchTime;
}
