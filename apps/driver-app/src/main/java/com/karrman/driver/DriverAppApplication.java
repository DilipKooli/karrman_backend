package com.karrman.driver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

@ComponentScan(basePackages = {
        "com.karrman.driver",    // Driver app code
        "com.karrman.common",   // Shared code
        "com.karrman.auth"      // Shared auth config
})
@SpringBootApplication
public class DriverAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(DriverAppApplication.class, args);
    }
}
