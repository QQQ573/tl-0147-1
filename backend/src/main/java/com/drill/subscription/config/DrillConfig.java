package com.drill.subscription.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "drill.subscription")
public class DrillConfig {
    private int rowsPerPackage = 50;
    private int drillsPerRow = 1000;
    private double packagePrice = 9.9;
    private int nextPackageDaysAhead = 3;
}
