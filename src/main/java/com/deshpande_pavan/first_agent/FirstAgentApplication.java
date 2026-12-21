package com.deshpande_pavan.first_agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableConfigurationProperties
public class FirstAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(FirstAgentApplication.class, args);
    }

}
