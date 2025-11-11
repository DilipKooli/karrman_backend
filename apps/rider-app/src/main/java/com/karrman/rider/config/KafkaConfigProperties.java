package com.karrman.rider.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "kafka")
public class KafkaConfigProperties {
    private String bootstrapServers;
    private String riderSdkTopic;
    private String driverSdkTopic;
    private String metroWebviewTopic;
    // more topics...

    // getters & setters
    public String getBootstrapServers() { return bootstrapServers; }
    public void setBootstrapServers(String bootstrapServers) { this.bootstrapServers = bootstrapServers; }
    public String getRiderSdkTopic() { return riderSdkTopic; }
    public void setRiderSdkTopic(String riderSdkTopic) { this.riderSdkTopic = riderSdkTopic; }
    public String getDriverSdkTopic() { return driverSdkTopic; }
    public void setDriverSdkTopic(String driverSdkTopic) { this.driverSdkTopic = driverSdkTopic; }
    public String getMetroWebviewTopic() { return metroWebviewTopic; }
    public void setMetroWebviewTopic(String metroWebviewTopic) { this.metroWebviewTopic = metroWebviewTopic; }
}
