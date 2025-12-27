package xyz.ryansbeanfactory.gimmick.trivia;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;
import xyz.ryansbeanfactory.gimmick.trivia.EventNov.EventType;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Getter @Setter
@Component
public class EventLoader {

    private static final String DATAPATH = "static/trivia/data.txt";
    private volatile List<EventNov> eventNovList = new ArrayList<>();
    private volatile boolean loading = false;
    private volatile boolean loaded = false;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public EventLoader() {}

    /**
     * Initialize and start loading events when the bean is created
     */
    @PostConstruct
    public void init() {
        loadEventsAsync();
    }

    /**
     * Cleanup executor on shutdown
     */
    @PreDestroy
    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private void loadEvents() throws IOException {
        List<EventNov> tempList = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(Objects.requireNonNull(
                        this.getClass().getClassLoader().getResourceAsStream(DATAPATH)
                ))
        )) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");

                if (parts.length < 4) {
                    System.err.println("Skipping invalid line: " + line);
                    continue;
                }

                try {
                    EventType type = EventType.valueOf(parts[0].toUpperCase());
                    int year = Integer.parseInt(parts[1].trim());
                    String content = parts[2];
                    String link = parts[3];

                    tempList.add(new EventNov(type, year, content, link));
                } catch (IllegalArgumentException e) {
                    System.err.println("Error parsing line: " + line + " - " + e.getMessage());
                }
            }
        }

        // Atomic update
        this.eventNovList = tempList;
        this.loaded = true;
        System.out.println("Successfully loaded " + tempList.size() + " events");
    }

    private void loadEventsAsync() {
        executor.submit(() -> {
            loading = true;
            try {
                loadEvents();
            } catch (IOException e) {
                System.err.println("Error while loading events: " + e.getMessage());
                e.printStackTrace();
            } finally {
                loading = false;
            }
        });
    }

    /**
     * Check if events are ready to use
     */
    public boolean isReady() {
        return loaded && !eventNovList.isEmpty();
    }

    /**
     * Get a copy of the events list (thread-safe)
     */
    public List<EventNov> getEventNovList() {
        return new ArrayList<>(eventNovList);
    }
}