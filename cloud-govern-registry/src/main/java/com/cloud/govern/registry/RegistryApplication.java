package com.cloud.govern.registry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Nacos 服务注册中心启动类
 * 
 * @author cloud-govern
 */
@SpringBootApplication
public class RegistryApplication {

    public static void main(String[] args) {
        SpringApplication.run(RegistryApplication.class, args);
        System.out.println("========================================");
        System.out.println("Cloud Govern Registry 启动成功!");
        System.out.println("Nacos Console: http://localhost:8848/nacos");
        System.out.println("========================================");
    }
}
