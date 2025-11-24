package com.aba1.service.impl;

import com.aba1.entity.enums.PageSize;
import com.aba1.entity.po.ChatSession;
import com.aba1.entity.query.ChatSessionQuery;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.mappers.ChatSessionMapper;
import com.aba1.service.ChatSessionService;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 聊天会话表 业务接口实现
 */
@Service("chatSessionService")
public class ChatSessionServiceImpl implements ChatSessionService {

    @Resource
    private ChatSessionMapper<ChatSession, ChatSessionQuery> chatSessionMapper;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<ChatSession> findListByParam(ChatSessionQuery param) {
        return this.chatSessionMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(ChatSessionQuery param) {
        return this.chatSessionMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<ChatSession> findListByPage(ChatSessionQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<ChatSession> list = this.findListByParam(param);
        PaginationResultVO<ChatSession> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(ChatSession bean) {
        return this.chatSessionMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<ChatSession> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.chatSessionMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<ChatSession> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.chatSessionMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(ChatSession bean, ChatSessionQuery param) {
        StringTools.checkParam(param);
        return this.chatSessionMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(ChatSessionQuery param) {
        StringTools.checkParam(param);
        return this.chatSessionMapper.deleteByParam(param);
    }

    /**
     * 根据SessionId获取对象
     */
    @Override
    public ChatSession getChatSessionBySessionId(Integer sessionId) {
        return this.chatSessionMapper.selectBySessionId(sessionId);
    }

    /**
     * 根据SessionId修改
     */
    @Override
    public Integer updateChatSessionBySessionId(ChatSession bean, Integer sessionId) {
        return this.chatSessionMapper.updateBySessionId(bean, sessionId);
    }

    /**
     * 根据SessionId删除
     */
    @Override
    public Integer deleteChatSessionBySessionId(Integer sessionId) {
        return this.chatSessionMapper.deleteBySessionId(sessionId);
    }

    /**
     * 根据User1IdAndUser2Id获取对象
     */
    @Override
    public ChatSession getChatSessionByUser1IdAndUser2Id(Integer user1Id, Integer user2Id) {
        return this.chatSessionMapper.selectByUser1IdAndUser2Id(user1Id, user2Id);
    }

    /**
     * 根据User1IdAndUser2IdAndWantedInfoId获取对象
     */
    @Override
    public ChatSession getChatSessionBySessionKey(Integer user1Id, Integer user2Id, Integer wantedInfoId) {
        return this.chatSessionMapper.selectBySessionKey(user1Id, user2Id, wantedInfoId);
    }

    /**
     * 根据User1IdAndUser2Id修改
     */
    @Override
    public Integer updateChatSessionByUser1IdAndUser2Id(ChatSession bean, Integer user1Id, Integer user2Id) {
        return this.chatSessionMapper.updateByUser1IdAndUser2Id(bean, user1Id, user2Id);
    }

    /**
     * 根据User1IdAndUser2Id删除
     */
    @Override
    public Integer deleteChatSessionByUser1IdAndUser2Id(Integer user1Id, Integer user2Id) {
        return this.chatSessionMapper.deleteByUser1IdAndUser2Id(user1Id, user2Id);
    }
}