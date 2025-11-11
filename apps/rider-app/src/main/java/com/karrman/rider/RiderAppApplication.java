package com.karrman.rider;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@Import(com.karrman.auth.config.AuthCoreConfig.class)
@SpringBootApplication
public class RiderAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(RiderAppApplication.class, args);
    }
}
