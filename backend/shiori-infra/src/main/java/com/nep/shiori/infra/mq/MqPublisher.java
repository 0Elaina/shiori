package com.nep.shiori.infra.mq;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class MqPublisher {

    private final RabbitTemplate rabbitTemplate;

    public <T> void publish(String exchange, String routingKey, String eventType, T payload) {
        publish(exchange, routingKey, MqEvent.of(eventType, payload));
    }

    public <T> void publish(String exchange, String routingKey, MqEvent<T> event) {
        rabbitTemplate.convertAndSend(exchange, routingKey, event);
        log.info("MQ 事件已发送: eventId={}, eventType={}, exchange={}, routingKey={}",
                event.eventId(), event.eventType(), exchange, routingKey);
    }
}
