package com.aba1.mappers;

import org.apache.ibatis.annotations.Param;

/**
 * 聊天会话表 数据库操作接口
 */
public interface ChatSessionMapper<T, P> extends BaseMapper<T, P> {

    /**
     * 根据SessionId更新
     */
    Integer updateBySessionId(@Param("bean") T t, @Param("sessionId") Integer sessionId);


    /**
     * 根据SessionId删除
     */
    Integer deleteBySessionId(@Param("sessionId") Integer sessionId);


    /**
     * 根据SessionId获取对象
     */
    T selectBySessionId(@Param("sessionId") Integer sessionId);


    /**
     * 根据User1IdAndUser2Id更新
     */
    Integer updateByUser1IdAndUser2Id(@Param("bean") T t, @Param("user1Id") Integer user1Id, @Param("user2Id") Integer user2Id);


    /**
     * 根据User1IdAndUser2Id删除
     */
    Integer deleteByUser1IdAndUser2Id(@Param("user1Id") Integer user1Id, @Param("user2Id") Integer user2Id);


    /**
     * 根据User1IdAndUser2Id获取对象
     */
    T selectByUser1IdAndUser2Id(@Param("user1Id") Integer user1Id, @Param("user2Id") Integer user2Id);


    /**
     * 根据User1IdAndUser2IdAndWantedInfoId获取对象
     */
    T selectBySessionKey(@Param("user1Id") Integer user1Id, @Param("user2Id") Integer user2Id, @Param("wantedInfoId") Integer wantedInfoId);

}
