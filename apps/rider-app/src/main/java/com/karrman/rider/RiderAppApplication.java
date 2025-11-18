package com.karrman.rider;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

@ComponentScan(basePackages = {
        "com.karrman.rider",    // Rider app code
        "com.karrman.common",   // Shared code
        "com.karrman.auth"      // Shared auth config
})

@SpringBootApplication
public class RiderAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(RiderAppApplication.class, args);
    }
}
