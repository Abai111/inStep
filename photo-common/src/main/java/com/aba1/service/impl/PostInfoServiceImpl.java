package com.aba1.service.impl;

import com.aba1.annotation.SensitiveCheck;
import com.aba1.entity.enums.ContentTypeEnum;
import com.aba1.entity.enums.PageSize;
import com.aba1.entity.po.PostImage;
import com.aba1.entity.po.PostInfo;
import com.aba1.entity.po.UserFocus;
import com.aba1.entity.query.PostImageQuery;
import com.aba1.entity.query.PostInfoQuery;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.query.UserFocusQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.entity.vo.PostInfoVO;
import com.aba1.mappers.PostImageMapper;
import com.aba1.mappers.PostInfoMapper;
import com.aba1.mappers.UserFocusMapper;
import com.aba1.service.PostInfoService;
import com.aba1.utils.CopyTools;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 帖子表 业务接口实现
 */
@Service("postInfoService")
public class PostInfoServiceImpl implements PostInfoService {

    @Resource
    private PostInfoMapper<PostInfo, PostInfoQuery> postInfoMapper;

    @Resource
    private PostImageMapper<PostImage, PostImageQuery> postImageMapper;

    @Resource
    private UserFocusMapper<UserFocus, UserFocusQuery> userFocusMapper;

    @Resource
    private com.aba1.component.EsSearchComponent esSearchComponent;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<PostInfo> findListByParam(PostInfoQuery param) {
        return this.postInfoMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(PostInfoQuery param) {
        return this.postInfoMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<PostInfoVO> findListByPage(PostInfoQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE10.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<PostInfo> postInfoList = this.findListByParam(param);
        // 转换为VO对象
        List<PostInfoVO> postInfoVOList = CopyTools.copyList(postInfoList, PostInfoVO.class);
        for (PostInfoVO postInfo : postInfoVOList) {
            List<PostImage> postImageList = postImageMapper.selectPostImageListByPostId(postInfo.getPostId());
            postInfo.setImagePath(postImageList);
        }
        PaginationResultVO<PostInfoVO> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), postInfoVOList);
        return result;
    }

    /**
     * 新增
     */
    @Override
    @SensitiveCheck(value = ContentTypeEnum.POST, fields = {"title", "content"})
    public Integer add(PostInfo bean) {
        Integer result = this.postInfoMapper.insert(bean);
        if (result > 0) {
            esSearchComponent.syncPostToEs(bean);
        }
        return result;
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<PostInfo> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.postInfoMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<PostInfo> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.postInfoMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(PostInfo bean, PostInfoQuery param) {
        StringTools.checkParam(param);
        return this.postInfoMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(PostInfoQuery param) {
        StringTools.checkParam(param);
        return this.postInfoMapper.deleteByParam(param);
    }

    /**
     * 根据PostId获取对象
     */
    @Override
    public PostInfo getPostInfoByPostId(Integer postId) {
        return this.postInfoMapper.selectByPostId(postId);
    }

    /**
     * 根据PostId修改
     */
    @Override
    @SensitiveCheck(value = ContentTypeEnum.POST, fields = {"title", "content"})
    public Integer updatePostInfoByPostId(PostInfo bean, Integer postId) {
        Integer result = this.postInfoMapper.updateByPostId(bean, postId);
        if (result > 0) {
            PostInfo updatedPost = this.postInfoMapper.selectByPostId(postId);
            if (updatedPost != null) {
                esSearchComponent.syncPostToEs(updatedPost);
            }
        }
        return result;
    }

    /**
     * 根据PostId删除
     */
    @Override
    public Integer deletePostInfoByPostId(Integer postId) {
        Integer result = this.postInfoMapper.deleteByPostId(postId);
        if (result > 0) {
            esSearchComponent.deletePostFromEs(postId);
        }
        return result;
    }

    @Override
    public void addPostImages(Integer newPostId, List<String> imagePaths) {
        if (imagePaths == null || imagePaths.isEmpty()) {
            return;
        }
        List<PostImage> postInfoImages = new ArrayList<>();
        for (String imagePath : imagePaths) {
            PostImage postInfoImage = new PostImage();
            postInfoImage.setPostId(newPostId);
            postInfoImage.setImagePath(imagePath);
            postInfoImages.add(postInfoImage);
        }
        this.postImageMapper.insertBatch(postInfoImages);
    }

    @Override
    public PostInfo findOneByPostInfoId(Integer postId) {
        return this.postInfoMapper.selectByPostId(postId);
    }

    @Override
    public PaginationResultVO<PostInfoVO> findFollowPostList(Integer userId, PostInfoQuery postInfoQuery) {
        //找到被关注者的id列表
        UserFocusQuery userFocusQuery = new UserFocusQuery();
        userFocusQuery.setUserId(String.valueOf(userId));
        List<UserFocus> userFocusList = userFocusMapper.selectList(userFocusQuery);
        postInfoQuery.setUserIdIn(userFocusList.stream().map(UserFocus::getFocusUserId).collect(Collectors.toList()).toString().replace("[", "").replace("]", ""));

        int count = this.findCountByParam(postInfoQuery);
        int pageSize = postInfoQuery.getPageSize() == null ? PageSize.SIZE15.getSize() : postInfoQuery.getPageSize();

        SimplePage page = new SimplePage(postInfoQuery.getPageNo(), count, pageSize);
        postInfoQuery.setSimplePage(page);
        List<PostInfo> postInfoList = this.findListByParam(postInfoQuery);
        // 转换为VO对象
        List<PostInfoVO> postInfoVOList = CopyTools.copyList(postInfoList, PostInfoVO.class);
        for (PostInfoVO postInfo : postInfoVOList) {
            List<PostImage> postImageList = postImageMapper.selectPostImageListByPostId(postInfo.getPostId());
            postInfo.setImagePath(postImageList);
        }
        PaginationResultVO<PostInfoVO> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), postInfoVOList);
        return result;
    }

    @Override
    public PaginationResultVO<PostInfoVO> findUserCollection(String userId, Integer pageNo, Integer pageSize) {
        pageSize = pageSize == null ? PageSize.SIZE15.getSize() : pageSize;
        pageNo = pageNo == null ? 1 : pageNo;
        int count = this.postInfoMapper.selectCollectedCount(userId);
        SimplePage page = new SimplePage(pageNo, count, pageSize);
        List<PostInfo> list = this.postInfoMapper.selectCollectedList(userId, page.getStart(), pageSize);

        List<PostInfoVO> postInfoVOList = CopyTools.copyList(list, PostInfoVO.class);
        for (PostInfoVO postInfo : postInfoVOList) {
            List<PostImage> postImageList = postImageMapper.selectPostImageListByPostId(postInfo.getPostId());
            postInfo.setImagePath(postImageList);
        }

        PaginationResultVO<PostInfoVO> result = new PaginationResultVO<>(count, pageSize, pageNo, page.getPageTotal(), postInfoVOList);
        return result;
    }
}