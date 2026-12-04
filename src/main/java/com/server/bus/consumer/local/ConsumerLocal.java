package com.server.bus.consumer.local;

import com.example.logstash.logging.EcsLogEvent;
import com.example.logstash.redis.LogstashQueuePublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.example.core.vo.KafkaPayloadVO; // 올바른 import 경로

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@Profile("local")
public class ConsumerLocal {
    private final LogstashQueuePublisher logstashQueuePublisher;

    @KafkaListener(topics = "test", groupId = "${spring.kafka.consumer.group-id}_monitor")
    public void onMessage(ConsumerRecord<String, KafkaPayloadVO> record) {
        int partition = record.partition(); // 항상 존재
        long offset = record.offset();      // 항상 존재

        log.info("Kafka test message received partition={} offset={}", partition, offset);

        EcsLogEvent evt = EcsLogEvent.of(
                Instant.now(),
                "INFO",
                "Kafka test message received",
                "business",     // event.category
                "kafka_test_message_received", // event.action
                "success",      // event.outcome
                "server-bus", // service.name
                System.getProperty("spring.profiles.active"),
                null,           // version
                null,           // hostName(별도 수집 시 채움)
                null,           // hostIp
                null,           // logger
                null,           // traceId
                null,           // spanId
                Map.of("entity", "News"), // labels
                new HashMap<>()
//                Map.of("news", newsData)  // app 확장영역에 도메인 데이터
        );


        logstashQueuePublisher.push(evt);
        // throw new RuntimeException("test"); // 실패→DLT 흐름 테스트 용도
    }

    @KafkaListener(topics = "test.DLT", groupId = "${spring.kafka.consumer.group-id}_dlt_monitor")
    public void onDltMessage(KafkaPayloadVO payload,
                             @Header(KafkaHeaders.ORIGINAL_TOPIC) String originalTopic,
                             @Header(KafkaHeaders.EXCEPTION_FQCN) String exceptionFqcn) {
        log.error("DLT received originalTopic={} exType={}", originalTopic, exceptionFqcn);
        // 모니터링/알림/수동복구 등
    }
}
