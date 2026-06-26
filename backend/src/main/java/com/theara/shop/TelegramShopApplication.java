package com.theara.shop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

import java.time.LocalDateTime;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TelegramShopApplication {
    public static void main(String[] args) {
        System.out.println("========== Telegram Shop starting " + LocalDateTime.now() + " ==========");
        SpringApplication.run(TelegramShopApplication.class, args);
        System.out.println("========== Telegram Shop started " + LocalDateTime.now() + " ==========");
    }
}
