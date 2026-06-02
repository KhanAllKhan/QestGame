package ru.rudny.dev.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class InterviewStateDto {
    private List<String> asked;       // уже заданные вопросы
    private List<QuestionDto> available;  // доступные для выбора

    @Data
    public static class QuestionDto {
        private String id;
        private String text;
        private int level;
        @JsonProperty("parent_id")
        private String parentId;
        private boolean alreadyAsked;
    }
}
