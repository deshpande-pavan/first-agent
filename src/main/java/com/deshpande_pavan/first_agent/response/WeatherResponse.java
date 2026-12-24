package com.deshpande_pavan.first_agent.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record WeatherResponse(
        @JsonProperty("name")
        String cityName,
        @JsonProperty("sys")
        Sys sys,
        @JsonProperty("main")
        Main main,
        @JsonProperty("weather")
        List<Weather> weather,
        @JsonProperty("wind")
        Wind wind,
        @JsonProperty("visibility")
        int visibility
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Sys(
            @JsonProperty("country")
            String country
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Wind(
            @JsonProperty("speed")
            double speed
    ) {
    }

    public record Main(
            @JsonProperty("temp")
            double temp,
            @JsonProperty("feels_like")
            double feelsLike,
            @JsonProperty("humidity")
            double humidity,
            @JsonProperty("temp_min")
            double tempMin,
            @JsonProperty("temp_max")
            double tempMax

    ) {
    }

    public record Weather(
            @JsonProperty("main")
            String main,
            @JsonProperty("description")
            String description
    ) {
    }
}
