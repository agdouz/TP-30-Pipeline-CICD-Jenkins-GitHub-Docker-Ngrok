package com.example.Point.of.sale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * Application principale Spring Boot pour le TP 30 (Pipeline CI/CD avec Jenkins, GitHub, Docker et ngrok).
 *
 * @author Mouad Agdouz (https://github.com/agdouz)
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class PointOfSaleApplication {

    public static void main(String[] args) {
        SpringApplication.run(PointOfSaleApplication.class, args);
    }
}

