package com.groupeisi.traceabilityservice;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableRabbit
public class TraceabilityServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TraceabilityServiceApplication.class, args);
    }

}
