package com.spendwise.expense;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.core.env.Environment;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@Slf4j
public class ExpenseServiceApplication {
    public static void main(String[] args) {
        var context = SpringApplication.run(ExpenseServiceApplication.class, args);
        Environment env = context.getEnvironment();
        String port = env.getProperty("server.port", "8082");
        String name = env.getProperty("spring.application.name", "expense-service");
        log.info("╔══════════════════════════════════════════════════╗");
        log.info("║   {} started on port {}              ║", name, port);
        log.info("║   Instance ID: {}:{}                      ║", name, port);
        log.info("║   Health: http://localhost:{}/actuator/health    ║", port);
        log.info("╚══════════════════════════════════════════════════╝");
    }
}
