package com.server.bus.consumer.prod;

import lombok.extern.slf4j.Slf4j;
import org.example.core.vo.KafkaPayloadVO;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("prod")
public class ConsumerProd {
    @KafkaListener(topics = "test", groupId = "${spring.kafka.consumer.group-id}_monitor")
    public void onMessage(KafkaPayloadVO payload,
                          @Header(KafkaHeaders.RECEIVED_KEY) String key,
                          @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                          @Header(KafkaHeaders.OFFSET) long offset) {
        log.info("consume key={} partition={} offset={} payload={}", key, partition, offset, payload);
        // throw new RuntimeException("test"); // 실패→DLT 흐름 테스트 용도
    }

    @KafkaListener(topics = "test.DLT", groupId = "${spring.kafka.consumer.group-id}_dlt_monitor")
    public void onDltMessage(KafkaPayloadVO payload,
                             @Header(KafkaHeaders.RECEIVED_KEY) String key,
                             @Header(KafkaHeaders.ORIGINAL_TOPIC) String originalTopic,
                             @Header(KafkaHeaders.EXCEPTION_FQCN) String exceptionFqcn,
                             @Header(KafkaHeaders.EXCEPTION_MESSAGE) String exceptionMessage) {
        log.error("DLT received key={} originalTopic={} exType={} exMsg={} payload={}",
                key, originalTopic, exceptionFqcn, exceptionMessage, payload);
        // 모니터링/알림/수동복구 등
    }
}
