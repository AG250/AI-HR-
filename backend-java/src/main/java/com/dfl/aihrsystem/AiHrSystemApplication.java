package com.dfl.aihrsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class AiHrSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiHrSystemApplication.class, args);
    }

}
