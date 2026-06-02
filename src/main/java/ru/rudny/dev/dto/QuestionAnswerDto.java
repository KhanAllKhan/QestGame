package ru.rudny.dev.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class QuestionAnswerDto {
    @JsonProperty("question_id")
    private String questionId;
    @JsonProperty("answer_text")
    private String answerText;
    private String type;            // correct | incorrect | without_inf

    @JsonProperty("brief_updated")
    private boolean briefUpdated;
    @JsonProperty("new_brief_fields")
    private List<String> newBriefFields;
    @JsonProperty("unlocked_questions")
    private List<String> unlockedQuestions;
}
