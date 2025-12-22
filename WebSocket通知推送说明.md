# WebSocket实时通知推送说明

## 功能概述

系统通知功能已集成WebSocket实时推送，当用户收到新通知时（关注、点赞、评论、回复等），会通过WebSocket实时推送到用户的客户端。

## 架构设计

### 1. 事件驱动架构

使用Spring事件机制解耦模块间依赖：

```
SystemNotificationHelper (photo-common)
    ↓ 发布事件
SystemNotificationEvent
    ↓ 监听
SystemNotificationEventListener (photo-web)
    ↓ 推送
WebSocket (Netty)
```

### 2. 核心组件

#### photo-common模块

- **SystemNotificationEvent.java** - 系统通知事件
    - 封装SystemNotification对象
    - 继承Spring ApplicationEvent

- **MessageDto.java** - 消息传输对象（已扩展）
    - 新增字段：
        - `notificationType` - 通知类型（1-系统消息 2-点赞 3-收藏 4-评论 5-关注 6-回复）
        - `notificationTitle` - 通知标题
        - `relatedId` - 相关ID（评论ID、帖子ID等）

- **SystemNotificationHelper.java** - 系统通知辅助类（已修改）
    - 注入`ApplicationEventPublisher`
    - 保存通知到数据库后发布`SystemNotificationEvent`事件
    - 使用异步事件处理，不阻塞主业务流程

#### photo-web模块

- **SystemNotificationEventListener.java** - 事件监听器（新建）
    - 监听`SystemNotificationEvent`
    - 将`SystemNotification`转换为`MessageDto`
    - 通过`MessageHandler`发送WebSocket消息
    - 使用`@Async`异步处理

- **PhotoWebApplication.java** - 主应用类（已修改）
    - 添加`@EnableAsync`注解启用异步支持

## 工作流程

1. **触发通知**：用户执行操作（关注、点赞、评论等）
2. **保存通知**：`SystemNotificationHelper`保存通知到数据库
3. **发布事件**：发布`SystemNotificationEvent`事件
4. **监听事件**：`SystemNotificationEventListener`异步监听事件
5. **转换消息**：将`SystemNotification`转换为`MessageDto`
6. **WebSocket推送**：通过`MessageHandler`推送到RabbitMQ
7. **分发消息**：RabbitMQ分发到所有服务实例
8. **发送客户端**：通过Netty WebSocket发送到用户客户端

## 消息格式

WebSocket推送的消息格式（MessageDto）：

```json
{
  "messageId": 123,
  "senderId": 456,
  "receiverId": 789,
  "contentType": 3,  // 3表示系统消息
  "content": "某用户关注了你",
  "sendTime": "2024-12-09 14:30:00",
  "readStatus": 0,  // 0-未读 1-已读
  "notificationType": 5,  // 5-关注
  "notificationTitle": "新关注",
  "relatedId": 101  // 相关ID
}
```

## 通知类型说明

| notificationType | 描述   | 触发场景    |
|------------------|------|---------|
| 1                | 系统消息 | 系统公告    |
| 2                | 点赞   | 评论被点赞   |
| 3                | 收藏   | 动态被收藏   |
| 4                | 评论   | 动态被评论   |
| 5                | 关注   | 被其他用户关注 |
| 6                | 回复   | 评论被回复   |

## 前端接收示例

前端需要监听WebSocket消息，当收到`contentType=3`（系统消息）时，进行相应处理：

```javascript
// WebSocket消息处理
websocket.onmessage = function(event) {
  const message = JSON.parse(event.data);
  
  // 判断是否为系统通知
  if (message.contentType === 3) {
    // 显示通知
    showNotification(message);
    
    // 更新未读数量
    updateUnreadCount();
    
    // 播放提示音（可选）
    playNotificationSound();
  }
};
```

## 优势特点

1. **解耦设计**：使用事件机制，模块间松耦合
2. **异步处理**：不阻塞主业务流程，提高性能
3. **实时推送**：基于WebSocket，用户体验好
4. **可扩展性**：易于添加新的通知类型
5. **分布式支持**：通过RabbitMQ支持多服务实例

## 配置要求

1. **RabbitMQ**：确保RabbitMQ服务正常运行
2. **WebSocket**：确保Netty WebSocket服务启动
3. **异步支持**：已添加`@EnableAsync`注解

## 测试验证

1. 用户A关注用户B
2. 用户B应实时收到WebSocket通知
3. 检查数据库`system_notification`表是否有记录
4. 查看日志确认事件发布和处理流程

## 注意事项

1. **性能考虑**：大量通知时，异步处理避免阻塞
2. **网络异常**：WebSocket推送失败不影响数据库保存
3. **离线消息**：用户离线时，通知保存在数据库，上线后可查看
4. **消息去重**：避免重复发送通知
