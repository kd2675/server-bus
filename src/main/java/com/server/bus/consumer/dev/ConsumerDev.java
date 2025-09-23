package com.server.bus.consumer.dev;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.example.core.vo.KafkaPayloadVO;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("dev")
public class ConsumerDev {
    @KafkaListener(topics = "test", groupId = "${spring.kafka.consumer.group-id}_monitor")
    public void onMessage(ConsumerRecord<String, KafkaPayloadVO> record) {
        String key = record.key();        // null 가능
        int partition = record.partition(); // 항상 존재
        long offset = record.offset();      // 항상 존재
        KafkaPayloadVO payload = record.value();

        log.info("consume key={} partition={} offset={} payload={}", key, partition, offset, payload);
        // throw new RuntimeException("test"); // 실패→DLT 흐름 테스트 용도
    }

    @KafkaListener(topics = "test.DLT", groupId = "${spring.kafka.consumer.group-id}_dlt_monitor")
    public void onDltMessage(@Payload KafkaPayloadVO payload,
                             @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String key,
                             @Header(KafkaHeaders.ORIGINAL_TOPIC) String originalTopic,
                             @Header(KafkaHeaders.EXCEPTION_FQCN) String exceptionFqcn,
                             @Header(KafkaHeaders.EXCEPTION_MESSAGE) String exceptionMessage) {
        log.error("DLT received key={} originalTopic={} exType={} exMsg={} payload={}",
                key, originalTopic, exceptionFqcn, exceptionMessage, payload);
        // 모니터링/알림/수동복구 등
    }
}
