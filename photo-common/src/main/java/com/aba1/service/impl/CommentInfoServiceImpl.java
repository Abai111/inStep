package com.aba1.service.impl;

import com.aba1.entity.enums.PageSize;
import com.aba1.entity.po.CommentInfo;
import com.aba1.entity.query.CommentInfoQuery;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.mappers.CommentInfoMapper;
import com.aba1.service.CommentInfoService;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 评论表 业务接口实现
 */
@Service("commentInfoService")
public class CommentInfoServiceImpl implements CommentInfoService {

    @Resource
    private CommentInfoMapper<CommentInfo, CommentInfoQuery> commentInfoMapper;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<CommentInfo> findListByParam(CommentInfoQuery param) {
        return this.commentInfoMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(CommentInfoQuery param) {
        return this.commentInfoMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<CommentInfo> findListByPage(CommentInfoQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<CommentInfo> list = this.findListByParam(param);
        PaginationResultVO<CommentInfo> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(CommentInfo bean) {
        return this.commentInfoMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<CommentInfo> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.commentInfoMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<CommentInfo> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.commentInfoMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(CommentInfo bean, CommentInfoQuery param) {
        StringTools.checkParam(param);
        return this.commentInfoMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(CommentInfoQuery param) {
        StringTools.checkParam(param);
        return this.commentInfoMapper.deleteByParam(param);
    }

    /**
     * 根据CommentId获取对象
     */
    @Override
    public CommentInfo getCommentInfoByCommentId(Integer commentId) {
        return this.commentInfoMapper.selectByCommentId(commentId);
    }

    /**
     * 根据CommentId修改
     */
    @Override
    public Integer updateCommentInfoByCommentId(CommentInfo bean, Integer commentId) {
        return this.commentInfoMapper.updateByCommentId(bean, commentId);
    }

    /**
     * 根据CommentId删除
     */
    @Override
    public Integer deleteCommentInfoByCommentId(Integer commentId) {
        return this.commentInfoMapper.deleteByCommentId(commentId);
    }
}