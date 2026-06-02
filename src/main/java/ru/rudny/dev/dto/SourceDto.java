package ru.rudny.dev.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SourceDto {
    private String id;
    private String name;
    private String description;
    private String type;
    @JsonProperty("time_minutes")
    private int timeMinutes;
    @JsonProperty("already_visited")
    private boolean alreadyVisited;
}
