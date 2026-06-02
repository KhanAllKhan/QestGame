package ru.rudny.dev.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class VisitResultDto {
    @JsonProperty("source_id")
    private String sourceId;
    private String name;
    private String description;
    @JsonProperty("time_spent_minutes")
    private int timeSpentMinutes;
    private LearnedDto learned;

    @Data
    public static class LearnedDto {
        private List<ItemDto> tools;
        private List<ItemDto> risks;
        private List<ItemDto> neutralizers;
    }

    @Data
    public static class ItemDto {
        private String id;
        private String name;
        private String description;
        @JsonProperty("is_true")
        private Boolean isTrue;  // только для инструментов
    }
}
