package ru.rudny.dev.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class SessionStateDto {
    @JsonProperty("session_id")
    private UUID sessionId;
    @JsonProperty("quest_id")
    private String questId;
    @JsonProperty("player_id")
    private String playerId;
    private String status;  // in_progress | completed

    @JsonProperty("interview_progress")
    private InterviewProgress interviewProgress;
    @JsonProperty("navigator_progress")
    private NavigatorProgress navigatorProgress;

    @Data
    public static class InterviewProgress {
        @JsonProperty("questions_asked")
        private List<String> questionsAsked;
        @JsonProperty("brief_fields")
        private List<String> briefFieldsFilled;
    }

    @Data
    public static class NavigatorProgress {
        @JsonProperty("current_node")
        private String currentNode;
        @JsonProperty("visited_nodes")
        private List<String> visitedNodes;
        @JsonProperty("visited_sources")
        private List<String> visitedSources;
        @JsonProperty("learned_tools")
        private List<String> learnedTools;
        @JsonProperty("learned_risks")
        private List<String> learnedRisks;
        @JsonProperty("learned_neutralizers")
        private List<String> learnedNeutralizers;
    }
}
