package xyz.ryansbeanfactory.controller.weather;

import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class WeatherUpdater {

    private final double[] NAIROBI_COORDINATES = {-1.2302285, 36.866615};

    private final String OPEN_METEO_API = "https://api.open-meteo.com/v1/forecast";

    private volatile WeatherData weatherCache = null;

    private final int REFRESH_INTERVAL = 3600;

    private final URI WEATHER_API_LINK;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public WeatherUpdater() {
        try {
            String link = OPEN_METEO_API +
                    "?latitude=" + NAIROBI_COORDINATES[0] +
                    "&longitude=" + NAIROBI_COORDINATES[1] +
                    "&current=temperature_2m,weathercode" +
                    "&timezone=Africa/Nairobi";
            WEATHER_API_LINK = new URI(link);
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }

        // Kick off first fetch, then schedule hourly refreshes
        updateWeather();
        scheduler.scheduleAtFixedRate(this::updateWeather, REFRESH_INTERVAL, REFRESH_INTERVAL, TimeUnit.SECONDS);
    }

    public CompletableFuture<WeatherData> fetchWeatherData() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(WEATHER_API_LINK)
                .GET()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new RuntimeException("Weather API returned status: " + response.statusCode());
                    }
                    return parseWeatherData(response.body());
                });
    }

    private void updateWeather() {
        fetchWeatherData()
                .thenAccept(data -> {
                    weatherCache = data;
                    System.out.printf("Updated: %.1f°C%n", data.temperature());
                })
                .exceptionally(e -> {
                    System.err.println("Weather fetch failed: " + e.getMessage());
                    return null;
                });
    }

    public WeatherData getWeather() {
        return weatherCache;
    }

    private WeatherData parseWeatherData(String json) {
        int currentBlock = json.indexOf("\"current\":");
        String current = json.substring(currentBlock);
        float temperature = extractFloat(current, "temperature_2m");
        int weathercode = extractInt(current, "weathercode");
        return new WeatherData(temperature, weatherSymbol(weathercode), Instant.now());
    }

    private float extractFloat(String json, String key) {
        String search = "\"" + key + "\":";
        int start = json.indexOf(search) + search.length();
        int end = json.indexOf(',', start);
        if (end == -1) end = json.indexOf('}', start);
        return Float.parseFloat(json.substring(start, end).trim());
    }

    private int extractInt(String json, String key) {
        String search = "\"" + key + "\":";
        int start = json.indexOf(search) + search.length();
        int end = json.indexOf(',', start);
        if (end == -1) end = json.indexOf('}', start);
        return Integer.parseInt(json.substring(start, end).trim());
    }

    public void addWeatherToModel(Model model) {
        WeatherData weather = getWeather();
        if (weather != null) {
            String weatherString = String.format(
                    "%s %.0f°C",
                    weather.weatherSymbol(),
                    weather.temperature()
            );
            model.addAttribute("weather", weatherString);
        } else {
            model.addAttribute("weather", "—");
        }
    }

    public record WeatherData(float temperature, String weatherSymbol, Instant timestamp) {

        boolean expired() {
            Instant now = Instant.now();
            return now.isBefore(timestamp) || now.isAfter(timestamp.plus(1, ChronoUnit.HOURS));
        }

    }

    public static String weatherSymbol(int code) {
        return switch (code) {
            case 0          -> "☀";   // clear sky
            case 1          -> "🌤";  // mainly clear
            case 2          -> "⛅";  // partly cloudy
            case 3          -> "☁";   // overcast
            case 45, 48     -> "🌫";  // fog / rime fog
            case 51, 53     -> "🌦";  // light/moderate drizzle
            case 55         -> "🌧";  // dense drizzle
            case 56, 57     -> "🌨";  // freezing drizzle
            case 61         -> "🌦";  // slight rain
            case 63, 65     -> "🌧";  // moderate/heavy rain
            case 66, 67     -> "🌨";  // freezing rain
            case 71, 73,
                 75, 77     -> "❄";   // snow / snow grains
            case 80         -> "🌦";  // slight showers
            case 81, 82     -> "🌧";  // moderate/violent showers
            case 85, 86     -> "❄";   // snow showers
            case 95, 96, 99 -> "⛈";  // thunderstorm (± hail)
            default         -> "?";
        };
    }
}