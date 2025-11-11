package com.karrman.driver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@Import(com.karrman.auth.config.AuthCoreConfig.class)
@SpringBootApplication
public class DriverAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(DriverAppApplication.class, args);
    }
}
