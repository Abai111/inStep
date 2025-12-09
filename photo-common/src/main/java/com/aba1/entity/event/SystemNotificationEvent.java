package com.aba1.entity.event;

import com.aba1.entity.po.SystemNotification;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 系统通知事件
 * 当系统通知创建后发布此事件，用于WebSocket实时推送
 */
@Getter
public class SystemNotificationEvent extends ApplicationEvent {

    /**
     * 系统通知对象
     */
    private final SystemNotification notification;

    public SystemNotificationEvent(Object source, SystemNotification notification) {
        super(source);
        this.notification = notification;
    }
}
