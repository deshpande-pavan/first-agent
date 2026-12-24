package com.deshpande_pavan.first_agent.config;

import com.deshpande_pavan.first_agent.response.WeatherResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class WeatherApiClient {
    private final RestClient restClient;
    private final String apiKey;

    public WeatherApiClient(WeatherProperties weatherProperties) {
        this.apiKey = weatherProperties.key();
        this.restClient = RestClient.builder()
                .baseUrl(weatherProperties.baseUrl())
                .requestFactory(new JdkClientHttpRequestFactory())
                .build();
    }

    public WeatherResponse fetchWeather(String city, String units) {
        log.info("Fetching weather for city: {}, units: {}", city, units);
        try {
            WeatherResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/weather")
                            .queryParam("q", city)
                            .queryParam("units", units)
                            .queryParam("appid", apiKey)
                            .build())
                    .retrieve()
                    .body(WeatherResponse.class);
            log.debug("Weather response for city={}: {}", city, response);
            return response;
        } catch (HttpClientErrorException.NotFound ex) {
            log.warn("Weather response for city={} not found (Status: {})", city, ex.getMessage());
            throw new IllegalArgumentException("City not found:'" + city + "'. Please check the city name and try again");
        } catch (HttpClientErrorException.Unauthorized ex) {
            log.error("Invalid weather api key (Status: {})", ex.getStatusCode(), ex);
            throw new IllegalStateException("Invalid weather api key. Please check your WEATHER_API_KEY in application.yaml");
        } catch (Exception ex) {
            log.error("Error while fetching weather for city: {}", city, ex);
            throw new RuntimeException("Error while fetching weather for city: " + city, ex);
        }
    }
}
