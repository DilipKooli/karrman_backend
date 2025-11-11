//package com.karrman.rider.config;
//
//import org.flywaydb.core.Flyway;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class FlywayManualConfig {
//
//    @Bean
//    public Flyway flyway(
//            @Value("${spring.datasource.url}") String url,
//            @Value("${spring.datasource.username}") String user,
//            @Value("${spring.datasource.password}") String pass) {
//
//        System.out.println("🔧 DB URL: " + url);
//        System.out.println("🔧 DB User: " + user);
//
//        try {
//            Class.forName("org.postgresql.Driver");
//            System.out.println("✅ PostgreSQL driver loaded successfully.");
//        } catch (ClassNotFoundException e) {
//            throw new IllegalStateException("PostgreSQL Driver not found", e);
//        }
//
//        Flyway flyway = Flyway.configure(FlywayManualConfig.class.getClassLoader())
//                .useDefaultClassLoader(true)   // ✅ allow Flyway to see runtime jars
//                .driver("org.postgresql.Driver") // ✅ tell Flyway what driver to use
//                .dataSource(url, user, pass)
//                .schemas("atlas_app", "atlas_driver_offer_bpp", "atlas_safety_dashboard")
//                .baselineOnMigrate(true)
//                .createSchemas(true)
//                .load();
//
//        flyway.migrate();
//        return flyway;
//    }
//}
