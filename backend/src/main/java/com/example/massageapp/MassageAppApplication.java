package com.example.massageapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class MassageAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(MassageAppApplication.class, args);
    }
}
