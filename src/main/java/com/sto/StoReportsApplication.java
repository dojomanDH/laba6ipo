package com.sto;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Главный класс Spring Boot приложения для формирования отчетов СТО
 */
@SpringBootApplication
public class StoReportsApplication {
    public static void main(String[] args) {
        SpringApplication.run(StoReportsApplication.class, args);
    }
}

