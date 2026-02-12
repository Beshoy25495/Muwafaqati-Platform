package com.masaratx.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class MasaratxEurekaServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(MasaratxEurekaServerApplication.class, args);
    }
}

