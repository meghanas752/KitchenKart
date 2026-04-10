package com.kitchenkart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * KitchenKart - Main Application Entry Point
 *
 * @SpringBootApplication combines:
 *   - @Configuration       : marks this as a config class
 *   - @EnableAutoConfiguration : auto-configures Spring (JPA, MVC, Thymeleaf, etc.)
 *   - @ComponentScan       : scans all classes in com.kitchenkart package
 *
 * Run this class to start the embedded Tomcat server on port 8080.
 * Access the app at: http://localhost:8080
 */
@SpringBootApplication
public class KitchenKartApplication {

    public static void main(String[] args) {
        SpringApplication.run(KitchenKartApplication.class, args);
    }
}
