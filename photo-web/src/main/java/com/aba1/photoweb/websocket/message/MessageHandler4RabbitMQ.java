package com.aba1.photoweb.websocket.message;

import com.aba1.entity.dto.MessageDto;
import com.aba1.photoweb.websocket.netty.ChannelContextUtils;
import com.aba1.utils.JsonUtils;
import com.rabbitmq.client.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeoutException;

@Component
@Slf4j
public class MessageHandler4RabbitMQ implements MessageHandler {

    private static final String RABBITMQ_EXCHANGE_NAME = "fanout_photo_exchange";

    private static final Integer MAX_RETRY_TIMES = 3;

    private static final String RABBITMQ_COUNT_KEY = "retry_count";

    @Value("${rabbitmq.host}")
    private String rabbitMqHost;

    @Value("${rabbitmq.port}")
    private Integer rabbitMqPort;

    private ConnectionFactory connectionFactory;

    private Connection connection;

    private Channel channel;

    @Resource
    private ChannelContextUtils channelContextUtils;

    //发送消息失败尝试
    private static void failMessageHandler(Channel channel, Delivery delivery, String queueName) throws IOException {
        Map<String, Object> headers = delivery.getProperties().getHeaders();
        if (headers == null) {
            headers = new HashMap<>();
        }
        Integer retryCount = 0;
        if (headers.containsKey(RABBITMQ_COUNT_KEY)) {
            retryCount = Integer.valueOf(headers.get(RABBITMQ_COUNT_KEY).toString());
        }
        if (retryCount < MAX_RETRY_TIMES - 1) {
            headers.put(RABBITMQ_COUNT_KEY, retryCount + 1);
            AMQP.BasicProperties properties = new AMQP.BasicProperties.Builder()
                    .headers(headers)
                    .build();
            channel.basicPublish("", queueName, properties, delivery.getBody());
            channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
        } else {
            log.error("消息发送失败,尝试次数:{}", retryCount);
            channel.basicReject(delivery.getEnvelope().getDeliveryTag(), false);
        }
    }

    @Override
    public void listenMessage() {
        connectionFactory = new ConnectionFactory();
        connectionFactory.setHost(rabbitMqHost);
        connectionFactory.setPort(rabbitMqPort);
        try {
            connection = connectionFactory.newConnection();
            channel = connection.createChannel();
            channel.exchangeDeclare(RABBITMQ_EXCHANGE_NAME, BuiltinExchangeType.FANOUT);
            String queueName = channel.queueDeclare().getQueue();
            channel.queueBind(queueName, RABBITMQ_EXCHANGE_NAME, "");

            Boolean autoAck = false;
            DeliverCallback deliverCallback = (consumerTag, delivery) -> {
                try {
                    String message = new String(delivery.getBody(), "UTF-8");
                    log.info("RabbitMq收到消息:{}", message);
                    MessageDto messageDto = JsonUtils.convertJson2Obj(message, MessageDto.class);
                    channelContextUtils.sendMessage(messageDto);
                    channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
                } catch (Exception e) {
                    log.error("消息处理异常:{}", e.getMessage());
                    failMessageHandler(channel, delivery, queueName);
                }
            };
            channel.basicConsume(queueName, autoAck, deliverCallback, consumerTag -> {
            });
        } catch (Exception e) {
            log.error("RabbitMq消息监听失败:{}", e.getMessage());
        }
    }

    @Override
    public void sendMessage(MessageDto messageDto) {
        try (Connection connection = connectionFactory.newConnection(); Channel channel = connection.createChannel()) {
            channel.exchangeDeclare(RABBITMQ_EXCHANGE_NAME, BuiltinExchangeType.FANOUT);
            String message = JsonUtils.convertObj2Json(messageDto);
            channel.basicPublish(RABBITMQ_EXCHANGE_NAME, "", null, message.getBytes("UTF-8"));
        } catch (IOException e) {
            log.error("RabbitMq发送消息异常:{}", e.getMessage(), e);
            throw new RuntimeException(e);
        } catch (Exception e) {
            log.error("RabbitMq发送消息异常:{}", e.getMessage(), e);
        }
    }


    @PreDestroy
    public void destroy() {
        try {
            if (channel != null && channel.isOpen()) {
                channel.close();
            }
            if (connection != null && connection.isOpen()) {
                connection.close();
            }
        } catch (IOException | TimeoutException e) {
            log.error("close 异常:{}", e.getMessage());
        }
    }
}
