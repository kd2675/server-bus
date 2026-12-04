package com.server.bus.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("local")
@ComponentScan(basePackages = {"com.example.logstash"})
public class LogstashConfig {
}
