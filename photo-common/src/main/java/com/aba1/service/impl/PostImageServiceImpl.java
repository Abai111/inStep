package com.aba1.service.impl;

import com.aba1.entity.enums.PageSize;
import com.aba1.entity.po.PostImage;
import com.aba1.entity.query.PostImageQuery;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.mappers.PostImageMapper;
import com.aba1.service.PostImageService;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 业务接口实现
 */
@Service("postImageService")
public class PostImageServiceImpl implements PostImageService {

    @Resource
    private PostImageMapper<PostImage, PostImageQuery> postImageMapper;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<PostImage> findListByParam(PostImageQuery param) {
        return this.postImageMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(PostImageQuery param) {
        return this.postImageMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<PostImage> findListByPage(PostImageQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<PostImage> list = this.findListByParam(param);
        PaginationResultVO<PostImage> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(PostImage bean) {
        return this.postImageMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<PostImage> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.postImageMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<PostImage> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.postImageMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(PostImage bean, PostImageQuery param) {
        StringTools.checkParam(param);
        return this.postImageMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(PostImageQuery param) {
        StringTools.checkParam(param);
        return this.postImageMapper.deleteByParam(param);
    }

    /**
     * 根据ImageId获取对象
     */
    @Override
    public PostImage getPostImageByImageId(Integer imageId) {
        return this.postImageMapper.selectByImageId(imageId);
    }

    /**
     * 根据ImageId修改
     */
    @Override
    public Integer updatePostImageByImageId(PostImage bean, Integer imageId) {
        return this.postImageMapper.updateByImageId(bean, imageId);
    }

    /**
     * 根据ImageId删除
     */
    @Override
    public Integer deletePostImageByImageId(Integer imageId) {
        return this.postImageMapper.deleteByImageId(imageId);
    }

    /**
     * 根据PostId删除
     */
    @Override
    public Integer deletePostImageByPostId(Integer postId) {
        return this.postImageMapper.deletePostImageByPostId(postId);
    }

    /**
     * 根据postId获取列表
     */
    @Override
    public List<PostImage> getPostImageListByPostId(Integer postId) {
        PostImageQuery query = new PostImageQuery();
        query.setPostId(postId);
        return this.findListByParam(query);
    }
}