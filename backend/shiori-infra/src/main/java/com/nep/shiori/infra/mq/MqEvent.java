package com.nep.shiori.infra.mq;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.nep.shiori.common.utils.TimeUtils;

public record MqEvent<T>(
        String eventId,
        String eventType,
        OffsetDateTime occurredAt,
        T payload) {

    public static <T> MqEvent<T> of(String eventType, T payload) {
        return new MqEvent<>(UUID.randomUUID().toString(), eventType, TimeUtils.utcNow(), payload);
    }
}
