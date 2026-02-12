package com.masaratx.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@SpringBootApplication
@EnableConfigServer
public class MasaratxCentralConfigApplication {
    public static void main(String[] args) {
        SpringApplication.run(MasaratxCentralConfigApplication.class, args);
    }
}

