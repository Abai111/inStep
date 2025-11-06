package com.aba1.photoweb.websocket.message;

import com.aba1.entity.dto.MessageDto;
import org.springframework.stereotype.Component;

@Component("messageHandler")
public interface MessageHandler {

    void listenMessage();

    void sendMessage(MessageDto messageDto);
}
