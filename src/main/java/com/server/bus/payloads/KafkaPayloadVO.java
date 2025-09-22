package com.server.bus.payloads;

import java.time.Instant;

public record KafkaPayloadVO(
        String orderId,
        String userId,
        int amount,
        String currency,
        Instant createdAt,
        String source,      // 이벤트 발행자 식별(옵션)
        Integer version     // 스키마 버전(옵션)
) {}