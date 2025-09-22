package com.server.bus.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaDltConfig {
    @Bean
    public NewTopic businessDltTopic() {
        return TopicBuilder.name("business.events.DLT")
                .partitions(6)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic businessTopic() {
        return TopicBuilder.name("business.events")
                .partitions(6) // DLT와 동일하게 6
                .replicas(1) // 운영은 2~3 권장
                .build();
    }
}
