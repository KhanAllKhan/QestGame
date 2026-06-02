package ru.rudny.dev.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MoveResultDto {
    private boolean success;
    private String error;             // если success=false — причина
    @JsonProperty("current_node")
    private String currentNode;
    @JsonProperty("time_spent_minutes")
    private int timeSpentMinutes;
    private EventDto event;           // null если события не было

    @Data
    public static class EventDto {
        private String id;
        private String name;
        private String description;
        private String effect;        // move_acceleration | edge_break | simple | ...
        @JsonProperty("time_delay")
        private int timeDelay;
    }
}
