package com.cloud.govern.monitor;

import de.codecentric.boot.admin.server.config.EnableAdminServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 服务监控中心启动类 - Spring Boot Admin
 * 
 * @author cloud-govern
 */
@EnableAdminServer
@SpringBootApplication
public class MonitorApplication {

    public static void main(String[] args) {
        SpringApplication.run(MonitorApplication.class, args);
        System.out.println("========================================");
        System.out.println("Cloud Govern Monitor 启动成功!");
        System.out.println("监控中心地址：http://localhost:9000");
        System.out.println("========================================");
    }
}
