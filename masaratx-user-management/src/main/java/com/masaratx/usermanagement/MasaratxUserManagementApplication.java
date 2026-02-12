package com.masaratx.usermanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableDiscoveryClient
@EnableJpaAuditing
@EnableJpaRepositories(basePackages = {"com.masaratx"})
@EntityScan(basePackages = {"com.masaratx"})
@ComponentScan(basePackages = {"com.masaratx"})
public class MasaratxUserManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(MasaratxUserManagementApplication.class, args);
    }
}

