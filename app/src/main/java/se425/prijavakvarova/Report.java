package se425.prijavakvarova;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Report {
    private long id;
    private String title;
    private String description;
    private String location;
    private LocalDateTime createdAt;

    public Report(long id, String title, String description, String location, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.location = location;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getCreatedAtText() {
        return createdAt.format(DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm"));
    }
}
