package com.masaratx.report;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableJpaAuditing
@EnableJpaRepositories(basePackages = {"com.masaratx"})
@EntityScan(basePackages = {"com.masaratx"})
@ComponentScan(basePackages = {"com.masaratx"})
public class MasaratxReportApplication {
    public static void main(String[] args) {
        SpringApplication.run(MasaratxReportApplication.class, args);
    }
}

