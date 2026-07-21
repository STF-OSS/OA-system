package com.oa2;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.oa2.dao")
public class Oa1Application {

    public static void main(String[] args) {
        SpringApplication.run(Oa1Application.class , args);
    }
}
