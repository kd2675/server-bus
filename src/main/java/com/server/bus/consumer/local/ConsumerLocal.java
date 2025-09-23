package com.server.bus.consumer.local;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.example.core.vo.KafkaPayloadVO; // 올바른 import 경로

@Slf4j
@Component
@Profile("local")
public class ConsumerLocal {
    @KafkaListener(topics = "test", groupId = "${spring.kafka.consumer.group-id}_monitor")
    public void onMessage(KafkaPayloadVO payload) {
        log.info("consume key={} partition={} offset={} payload={}", payload);
        // throw new RuntimeException("test"); // 실패→DLT 흐름 테스트 용도
    }

    @KafkaListener(topics = "test.DLT", groupId = "${spring.kafka.consumer.group-id}_dlt_monitor")
    public void onDltMessage(KafkaPayloadVO payload) {
        log.error("DLT received key={} originalTopic={} exType={} exMsg={} payload={}",
                payload);
        // 모니터링/알림/수동복구 등
    }
}
