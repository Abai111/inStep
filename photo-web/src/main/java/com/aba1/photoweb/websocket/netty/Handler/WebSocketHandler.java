package com.aba1.photoweb.websocket.netty.Handler;

import com.aba1.entity.dto.MessageDto;
import com.aba1.entity.enums.ChatMessageTypeEnum;
import com.aba1.entity.enums.ReadStatusEnum;
import com.aba1.entity.po.ChatMessage;
import com.aba1.entity.po.ChatSession;
import com.aba1.photoweb.websocket.message.MessageHandler;
import com.aba1.photoweb.websocket.netty.ChannelContextUtils;
import com.aba1.service.ChatMessageService;
import com.aba1.service.ChatSessionService;
import com.aba1.utils.JsonUtils;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

@Component
@ChannelHandler.Sharable
@Slf4j
public class WebSocketHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    @Resource
    private ChannelContextUtils channelContextUtils;

    @Resource
    private ChatMessageService chatMessageService;

    @Resource
    private ChatSessionService chatSessionService;

    @Resource
    private MessageHandler messageHandler;

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        log.info("有新的WebSocket连接加入，channel: {}", ctx.channel().id());
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        log.info("WebSocket连接断开，channel: {}", ctx.channel().id());
        // 移除channel上下文
        channelContextUtils.removeContext(ctx.channel());
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame frame) throws Exception {
        String text = frame.text();
        log.info("收到WebSocket消息: {}", text);

        try {
            // 解析消息
            MessageDto messageDto = JsonUtils.convertJson2Obj(text, MessageDto.class);

            // 获取发送者ID（从channel属性中获取）
            String userIdStr = channelContextUtils.getUserId(ctx.channel());
            if (userIdStr == null) {
                log.error("无法获取用户ID，channel未绑定用户");
                return;
            }
            Integer senderId = Integer.valueOf(userIdStr);

            // 验证消息类型
            if (messageDto.getContentType() == null) {
                log.error("消息类型不能为空");
                return;
            }

            // 只处理文本和图片消息，忽略其他类型（如心跳消息）
            if (!ChatMessageTypeEnum.TEXT.getType().equals(messageDto.getContentType())
                    && !ChatMessageTypeEnum.IMAGE.getType().equals(messageDto.getContentType())) {
                log.debug("忽略非聊天消息类型: {}", messageDto.getContentType());
                return;
            }

            // 验证接收者ID
            if (messageDto.getReceiverId() == null) {
                log.error("接收者ID不能为空");
                return;
            }

            // 设置发送者ID
            messageDto.setSenderId(senderId);

            // 处理消息
            handleChatMessage(messageDto);

        } catch (Exception e) {
            log.error("处理WebSocket消息异常: {}", e.getMessage(), e);
        }
    }

    /**
     * 处理聊天消息
     */
    private void handleChatMessage(MessageDto messageDto) {
        Integer senderId = messageDto.getSenderId();
        Integer receiverId = messageDto.getReceiverId();

        // 获取或创建会话
        Integer sessionId = getOrCreateSession(senderId, receiverId);
        messageDto.setSessionId(sessionId);

        // 创建ChatMessage对象
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setSessionId(sessionId);
        chatMessage.setSenderId(senderId);
        chatMessage.setReceiverId(receiverId);
        chatMessage.setContentType(messageDto.getContentType());
        chatMessage.setContent(messageDto.getContent());
        chatMessage.setFileUrl(messageDto.getFileUrl());
        chatMessage.setFileName(messageDto.getFileName());
        chatMessage.setFileSize(messageDto.getFileSize());
        chatMessage.setSendTime(messageDto.getSendTime() != null ? messageDto.getSendTime() : new Date());
        chatMessage.setReadStatus(ReadStatusEnum.UNREAD.getValue());
        chatMessage.setMessageStatus(1);

        // 保存消息到数据库
        chatMessageService.add(chatMessage);
        messageDto.setMessageId(chatMessage.getMessageId());
        messageDto.setSendTime(chatMessage.getSendTime());
        messageDto.setReadStatus(chatMessage.getReadStatus());

        // 更新会话的最后消息信息
        updateSessionLastMessage(sessionId, chatMessage.getMessageId(), senderId, receiverId);

        // 通过RabbitMQ发送消息（会推送给接收者）
        messageHandler.sendMessage(messageDto);

        log.info("处理聊天消息成功，消息ID: {}, 发送者: {}, 接收者: {}",
                chatMessage.getMessageId(), senderId, receiverId);
    }

    /**
     * 获取或创建会话
     */
    private Integer getOrCreateSession(Integer user1Id, Integer user2Id) {
        // 确保user1Id < user2Id，保证会话的唯一性
        if (user1Id > user2Id) {
            int temp = user1Id;
            user1Id = user2Id;
            user2Id = temp;
        }

        ChatSession session = chatSessionService.getChatSessionByUser1IdAndUser2Id(user1Id, user2Id);
        if (session == null) {
            // 创建新会话
            session = new ChatSession();
            session.setUser1Id(user1Id);
            session.setUser2Id(user2Id);
            session.setUnreadCount1(0);
            session.setUnreadCount2(0);
            session.setCreateTime(new Date());
            session.setUpdateTime(new Date());
            chatSessionService.add(session);
            // 重新查询获取sessionId
            session = chatSessionService.getChatSessionByUser1IdAndUser2Id(user1Id, user2Id);
        }

        return session.getSessionId();
    }

    /**
     * 更新会话的最后消息信息
     */
    private void updateSessionLastMessage(Integer sessionId, Integer messageId, Integer senderId, Integer receiverId) {
        ChatSession session = chatSessionService.getChatSessionBySessionId(sessionId);
        if (session == null) {
            return;
        }

        ChatSession updateSession = new ChatSession();
        updateSession.setLastMessageId(messageId);
        updateSession.setLastMessageTime(new Date());

        // 更新未读消息数
        if (session.getUser1Id().equals(receiverId)) {
            updateSession.setUnreadCount1(session.getUnreadCount1() + 1);
        } else if (session.getUser2Id().equals(receiverId)) {
            updateSession.setUnreadCount2(session.getUnreadCount2() + 1);
        }

        chatSessionService.updateChatSessionBySessionId(updateSession, sessionId);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        log.error("WebSocket处理异常: {}", cause.getMessage(), cause);
        ctx.close();
    }
}
