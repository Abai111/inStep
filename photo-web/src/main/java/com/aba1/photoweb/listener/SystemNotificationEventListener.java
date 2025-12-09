package com.aba1.photoweb.listener;

import com.aba1.entity.dto.MessageDto;
import com.aba1.entity.enums.ChatMessageTypeEnum;
import com.aba1.entity.event.SystemNotificationEvent;
import com.aba1.entity.po.SystemNotification;
import com.aba1.photoweb.websocket.message.MessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 系统通知事件监听器
 * 监听SystemNotificationEvent，通过WebSocket实时推送通知给用户
 */
@Component
@Slf4j
public class SystemNotificationEventListener {

    @Resource
    private MessageHandler messageHandler;

    /**
     * 监听系统通知事件，通过WebSocket推送给接收者
     * 使用@Async注解实现异步处理，不阻塞主业务流程
     */
    @EventListener
    @Async
    public void handleSystemNotificationEvent(SystemNotificationEvent event) {
        try {
            SystemNotification notification = event.getNotification();
            if (notification == null) {
                log.warn("系统通知事件中的通知对象为空");
                return;
            }

            // 将SystemNotification转换为MessageDto
            MessageDto messageDto = convertToMessageDto(notification);

            // 通过WebSocket推送消息
            messageHandler.sendMessage(messageDto);

            log.info("系统通知已通过WebSocket推送：messageId={}, receiverId={}, type={}",
                    notification.getMessageId(), notification.getReceiverId(), notification.getNotificationType());
        } catch (Exception e) {
            log.error("处理系统通知事件失败", e);
        }
    }

    /**
     * 将SystemNotification转换为MessageDto
     */
    private MessageDto convertToMessageDto(SystemNotification notification) {
        MessageDto messageDto = new MessageDto();

        // 基本信息
        messageDto.setMessageId(notification.getMessageId());
        messageDto.setSenderId(notification.getSenderId());
        messageDto.setReceiverId(notification.getReceiverId());

        // 消息类型：系统消息
        messageDto.setContentType(ChatMessageTypeEnum.SYSTEM.getType());

        // 通知内容
        messageDto.setContent(notification.getContent());
        messageDto.setSendTime(notification.getSendTime());
        messageDto.setReadStatus(notification.getReadStatus());

        // 系统通知特有字段
        messageDto.setNotificationType(notification.getNotificationType());
        messageDto.setNotificationTitle(notification.getNotificationTitle());
        messageDto.setRelatedId(notification.getRelatedId());

        return messageDto;
    }
}
