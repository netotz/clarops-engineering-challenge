package com.clara.challenge.features.trace;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class TraceConfiguration {

    @Bean
    Clock traceClock() {
        return Clock.systemUTC();
    }
}
