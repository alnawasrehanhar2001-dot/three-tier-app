package com.example.timecapsule;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TimeCapsuleApplication {

    public static void main(String[] args) {
        SpringApplication.run(TimeCapsuleApplication.class, args);
    }

    /** Injected wherever the time matters, so tests can move it forward. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
