package com.bird.fly;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

@SpringBootApplication
@MapperScan("com.bird.fly.infrastructure.persistence")
public class FlyApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlyApplication.class, args);
    }

    @Bean
    public ApplicationListener<ApplicationReadyEvent> readyEventApplicationListener(Environment env) {
        return event -> {
            String port = env.getProperty("server.port", "8080");
            String contextPath = env.getProperty("server.servlet.context-path", "");
            String appName = env.getProperty("spring.application.name", "tiny-fly");

            String localUrl = "http://localhost:" + port + contextPath;
            String swaggerUrl = "http://localhost:" + port + contextPath + "/doc.html";

            System.out.println();
            System.out.println("  ┌────────────────────────────────────────────────────────────┐");
            System.out.println("  │                                                            │");
            System.out.printf("  │   🚀 %-54s │%n", appName + " started successfully!");
            System.out.println("  │                                                            │");
            System.out.println("  │   📡 API Endpoints:                                        │");
            System.out.printf("  │      Local:    %-42s │%n", localUrl);
            System.out.printf("  │      Swagger:  %-42s │%n", swaggerUrl);
            System.out.println("  │                                                            │");
            System.out.println("  └────────────────────────────────────────────────────────────┘");
            System.out.println();
        };
    }

}
