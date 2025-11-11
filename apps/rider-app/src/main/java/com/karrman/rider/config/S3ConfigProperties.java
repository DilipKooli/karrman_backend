package com.karrman.rider.config;//package com.karrman.rider.config;
//
//import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.stereotype.Component;
//
//@Component
//@ConfigurationProperties(prefix = "aws.s3")
//public class S3ConfigProperties {
//    private String bucket;
//    private String region;
//    // accessKey, secretKey (if you don’t rely on default chain)
//
//    // getters & setters
//    public String getBucket() { return bucket; }
//    public void setBucket(String bucket) { this.bucket = bucket; }
//    public String getRegion() { return region; }
//    public void setRegion(String region) { this.region = region; }
//}


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "s3")
public class S3ConfigProperties {
    private String bucket;

    public String getBucket() {
        return bucket;
    }

    public void setBucket(String bucket) {
        this.bucket = bucket;
    }

    private String region;

    public String getAccessKey() {
        return accessKey;
    }

    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    private String accessKey;
    private String secretKey;

    // getters/setters
}
