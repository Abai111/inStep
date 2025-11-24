package com.aba1.service;

import com.aba1.entity.po.ChatSession;
import com.aba1.entity.query.ChatSessionQuery;
import com.aba1.entity.vo.PaginationResultVO;

import java.util.List;


/**
 * 聊天会话表 业务接口
 */
public interface ChatSessionService {

    /**
     * 根据条件查询列表
     */
    List<ChatSession> findListByParam(ChatSessionQuery param);

    /**
     * 根据条件查询列表
     */
    Integer findCountByParam(ChatSessionQuery param);

    /**
     * 分页查询
     */
    PaginationResultVO<ChatSession> findListByPage(ChatSessionQuery param);

    /**
     * 新增
     */
    Integer add(ChatSession bean);

    /**
     * 批量新增
     */
    Integer addBatch(List<ChatSession> listBean);

    /**
     * 批量新增/修改
     */
    Integer addOrUpdateBatch(List<ChatSession> listBean);

    /**
     * 多条件更新
     */
    Integer updateByParam(ChatSession bean, ChatSessionQuery param);

    /**
     * 多条件删除
     */
    Integer deleteByParam(ChatSessionQuery param);

    /**
     * 根据SessionId查询对象
     */
    ChatSession getChatSessionBySessionId(Integer sessionId);


    /**
     * 根据SessionId修改
     */
    Integer updateChatSessionBySessionId(ChatSession bean, Integer sessionId);


    /**
     * 根据SessionId删除
     */
    Integer deleteChatSessionBySessionId(Integer sessionId);


    /**
     * 根据User1IdAndUser2Id获取对象
     */
    ChatSession getChatSessionByUser1IdAndUser2Id(Integer user1Id, Integer user2Id);

    /**
     * 根据User1IdAndUser2IdAndWantedInfoId获取对象
     */
    ChatSession getChatSessionBySessionKey(Integer user1Id, Integer user2Id, Integer wantedInfoId);

    /**
     * 根据User1IdAndUser2Id修改
     */
    Integer updateChatSessionByUser1IdAndUser2Id(ChatSession bean, Integer user1Id, Integer user2Id);


    /**
     * 根据User1IdAndUser2Id删除
     */
    Integer deleteChatSessionByUser1IdAndUser2Id(Integer user1Id, Integer user2Id);

}