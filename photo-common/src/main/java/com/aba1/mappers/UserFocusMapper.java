package com.aba1.mappers;

import com.aba1.entity.po.UserInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 数据库操作接口
 */
public interface UserFocusMapper<T, P> extends BaseMapper<T, P> {

    /**
     * 根据UserIdAndFocusUserId更新
     */
    Integer updateByUserIdAndFocusUserId(@Param("bean") T t, @Param("userId") String userId, @Param("focusUserId") String focusUserId);


    /**
     * 根据UserIdAndFocusUserId删除
     */
    Integer deleteByUserIdAndFocusUserId(@Param("userId") String userId, @Param("focusUserId") String focusUserId);


    /**
     * 根据UserIdAndFocusUserId获取对象
     */
    T selectByUserIdAndFocusUserId(@Param("userId") String userId, @Param("focusUserId") String focusUserId);

    List<UserInfo> selectFocusList(@Param("userId") String userId, @Param("nickName") String nickName, @Param("start") Integer start, @Param("pageSize") Integer pageSize, @Param("currentUserId") String currentUserId);

    Integer selectFocusCount(@Param("userId") String userId, @Param("nickName") String nickName);

    List<UserInfo> selectFansList(@Param("userId") String userId, @Param("nickName") String nickName, @Param("start") Integer start, @Param("pageSize") Integer pageSize, @Param("currentUserId") String currentUserId);

    Integer selectFansCount(@Param("userId") String userId, @Param("nickName") String nickName);
}
