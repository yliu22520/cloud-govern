package com.cloud.govern.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Nacos 配置中心启动类
 * 
 * @author cloud-govern
 */
@SpringBootApplication
public class ConfigApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigApplication.class, args);
        System.out.println("========================================");
        System.out.println("Cloud Govern Config 启动成功!");
        System.out.println("配置中心地址：http://localhost:8849");
        System.out.println("========================================");
    }
}
