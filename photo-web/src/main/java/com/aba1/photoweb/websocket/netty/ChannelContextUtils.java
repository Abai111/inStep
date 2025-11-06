package com.aba1.photoweb.websocket.netty;

import com.aba1.component.RedisComponent;
import com.aba1.entity.dto.MessageDto;
import com.aba1.utils.StringTools;
import com.alibaba.fastjson.JSON;
import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.util.AttributeKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class ChannelContextUtils {
    //私聊
    private static final ConcurrentHashMap<String, Channel> USER_CONTEXT_MAP = new ConcurrentHashMap<>();

    @Resource
    private RedisComponent redisComponent;

    public void addContext(String userId, Channel channel) {
        try {
            String channelId = channel.id().toString();
            AttributeKey<String> attributeKey = AttributeKey.valueOf("channelId");
            if (!AttributeKey.exists(channelId)) {
                attributeKey = AttributeKey.newInstance(channelId);
            } else {
                attributeKey = AttributeKey.valueOf(channelId);
            }
            channel.attr(attributeKey).set(userId);

            USER_CONTEXT_MAP.put(userId, channel);

        } catch (Exception e) {
            log.error("添加channel上下文失败:{}", e.getMessage());
        }
    }

    public void sendMessage(MessageDto messageDto) {
        sendMessage2User(messageDto);
    }

    private void sendMessage2User(MessageDto chatMessage) {
        if (chatMessage == null) {
            return;
        }
        Channel channel = USER_CONTEXT_MAP.get(chatMessage.getReceiverId().toString());

        if (channel == null) {
            return;
        }
        channel.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(chatMessage)));

    }

    public void closeContext(String userId) {
        if (StringTools.isEmpty(userId)) {
            return;
        }
        Channel channel = USER_CONTEXT_MAP.get(userId);
        USER_CONTEXT_MAP.remove(userId);
        if (channel != null) {
            channel.close();
        }
    }


}
