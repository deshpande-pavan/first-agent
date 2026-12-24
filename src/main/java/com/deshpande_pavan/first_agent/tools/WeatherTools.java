package com.deshpande_pavan.first_agent.tools;

import com.deshpande_pavan.first_agent.config.WeatherApiClient;
import com.deshpande_pavan.first_agent.response.WeatherResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherTools {
    private final WeatherApiClient weatherApiClient;

    @Tool(description = """
            Get the current weather for a given city.
            Returns temperature, feels-like temperature, humidity, wind speed,
            weather condition and visibility.
            Use 'metric' for Celsius (default), 'imperial' for Fahrenheit.
            """)
    public String getCurrentWeather(
            @ToolParam(description = "The name of the city, e.g., 'London', 'Tokyo', 'Mumbai'") String city,
            @ToolParam(description = "Unit system: 'metric' for Celsius, 'imperial' for Fahrenheit. Default is 'metric'.") String units) {
        log.info("Fetching weather for city: {}, units: {}", city, units);
        String resolvedUnits = (units == null || units.isBlank()) ? "metric" : units;
        String unitSymbol = "imperial".equals(resolvedUnits) ? "°F" : "°C";
        String windUnit = "imperial".equals(resolvedUnits) ? "mph" : "m/s";
        WeatherResponse response;
        try {
             response = weatherApiClient.fetchWeather(city, resolvedUnits);
            WeatherResponse.Weather condition = response.weather().isEmpty() ?
                    new WeatherResponse.Weather("Unknown", "unknown")
                    : response.weather().getFirst();
            return String.format("""
                            Weather in %s, %s:
                            Temperature : %.1f%s (feels like %.1f%s)
                            Min / Max   : %.1f%s / %.1f%s
                            Humidity    : %d%%
                            Wind Speed  : %.1f %s
                            Condition   : %s (%s)
                            Visibility  : %d meters
                            """,
                    response.cityName(), response.sys().country(),
                    response.main().temp(), unitSymbol, response.main().feelsLike(), unitSymbol,
                    response.main().tempMin(), unitSymbol, response.main().tempMax(), unitSymbol,
                    response.main().humidity(),
                    response.wind().speed(), windUnit,
                    condition.main(), condition.description(),
                    response.visibility()
            );
        } catch (IllegalArgumentException e) {
            // 404 - try capitalized city name as fallback
            if (e.getMessage() != null && e.getMessage().contains("not found")) {
                String capitalizedCity = Character.toUpperCase(city.charAt(0)) + city.substring(1);
                log.debug("Trying capitalized city: {} -> {}", city, capitalizedCity);
                response = weatherApiClient.fetchWeather(capitalizedCity, resolvedUnits);
            } else {
                throw e;
            }
        } catch (Exception e) {
            String originalError = e.getMessage();
            if (originalError != null && originalError.contains("not found")) {
                log.warn("Both attempts failed for city: {} - {}", city, originalError);
                return "Could not find weather data for city: " + city + ". Please verify the city name exists and try again.";
            } else {
                log.error("Weather lookup failed for city: {}, units: ", resolvedUnits, e);
                return "Could not fetch weather for city: " + city + ", units: " + units + ": " + e.getMessage();
            }
        }
        return "";
    }

}
