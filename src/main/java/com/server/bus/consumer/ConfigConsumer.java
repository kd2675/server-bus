package com.server.bus.consumer;

import com.server.bus.payloads.KafkaPayloadVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ConfigConsumer {
    @KafkaListener(
            topics = "test",
            groupId = "group_1"
    )
    public void listen(Object data) {
        log.info("Received Message in group_1: {}", data);
    }

    @KafkaListener(
            topics = "business.events",
            groupId = "business-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onMessage(KafkaPayloadVO payload,
                          @Header(KafkaHeaders.RECEIVED_KEY) String key,
                          @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                          @Header(KafkaHeaders.OFFSET) long offset) {
        log.info("consume key={} partition={} offset={} payload={}", key, partition, offset, payload);
        // throw new RuntimeException("test"); // 실패→DLT 흐름 테스트 용도
    }

    @KafkaListener(topics = "business.events.DLT", groupId = "business-dlt-monitor")
    public void onDltMessage(Object payload,
                             @Header(KafkaHeaders.RECEIVED_KEY) String key,
                             @Header(KafkaHeaders.ORIGINAL_TOPIC) String originalTopic,
                             @Header(KafkaHeaders.EXCEPTION_FQCN) String exceptionFqcn,
                             @Header(KafkaHeaders.EXCEPTION_MESSAGE) String exceptionMessage) {
        log.error("DLT received key={} originalTopic={} exType={} exMsg={} payload={}",
                key, originalTopic, exceptionFqcn, exceptionMessage, payload);
        // 모니터링/알림/수동복구 등
    }
}
