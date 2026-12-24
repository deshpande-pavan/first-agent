package com.deshpande_pavan.first_agent.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "weather.api")
public record WeatherProperties(String key, String baseUrl) {

}
