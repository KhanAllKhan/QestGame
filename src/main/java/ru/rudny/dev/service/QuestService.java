package ru.rudny.dev.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rudny.dev.dto.QuestDto;
import ru.rudny.dev.dto.SessionStateDto;
import ru.rudny.dev.model.GameSession;
import ru.rudny.dev.model.QuestTemplate;
import ru.rudny.dev.model.WorldEntity;
import ru.rudny.dev.repository.GameSessionRepository;
import ru.rudny.dev.repository.QuestTemplateRepository;
import ru.rudny.dev.repository.WorldEntityRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuestService {

    private final QuestTemplateRepository questRepo;
    private final GameSessionRepository sessionRepo;
    private final WorldEntityRepository worldRepo;
    private final ObjectMapper objectMapper;

    /**
     * Получить описание квеста и стейкхолдеров
     */
    public QuestDto getQuestInfo(String questId) {
        QuestTemplate quest = questRepo.findById(questId)
                .orElseThrow(() -> new IllegalArgumentException("Квест не найден: " + questId));

        QuestDto dto = new QuestDto();
        dto.setId(quest.getId());
        dto.setName(quest.getName());
        dto.setDescription(quest.getContent().path("description").asText());

        List<WorldEntity> stakeholders = worldRepo.findByEntityType("stakeholder");
        dto.setStakeholders(stakeholders.stream().map(st -> {
            QuestDto.StakeholderDto s = new QuestDto.StakeholderDto();
            s.setId(st.getId());
            s.setName(st.getProperties().path("name").asText());
            s.setDescription(st.getProperties().path("description").asText());
            return s;
        }).toList());

        return dto;
    }

    /**
     * Начать квест — создать новую game_session
     */
    @Transactional
    public SessionStateDto startQuest(String playerId, String questId) {
        questRepo.findById(questId)
                .orElseThrow(() -> new IllegalArgumentException("Квест не найден: " + questId));

        // Начальное состояние сессии
        ObjectNode state = objectMapper.createObjectNode();
        state.put("current_quest_id", questId);
        state.put("status", "in_progress");

        ObjectNode interview = objectMapper.createObjectNode();
        interview.set("selected_questions", objectMapper.createArrayNode());
        interview.set("brief_fields_filled", objectMapper.createArrayNode());
        state.set("interview", interview);

        ObjectNode navigator = objectMapper.createObjectNode();
        navigator.putNull("current_node");
        navigator.set("visited_nodes", objectMapper.createArrayNode());
        navigator.set("visited_sources", objectMapper.createArrayNode());
        navigator.set("learned_tools", objectMapper.createArrayNode());
        navigator.set("learned_risks", objectMapper.createArrayNode());
        navigator.set("learned_neutralizers", objectMapper.createArrayNode());
        state.set("navigator", navigator);

        state.set("inventory", objectMapper.createArrayNode());

        GameSession session = new GameSession();
        session.setPlayerId(playerId);
        session.setCurrentState(state);
        session = sessionRepo.save(session);

        return toSessionStateDto(session);
    }

    /**
     * Получить состояние сессии
     */
    public SessionStateDto getSession(UUID sessionId, String playerId) {
        GameSession session = getOwnedSession(sessionId, playerId);
        return toSessionStateDto(session);
    }

    // ── Вспомогательные ──────────────────────────────────────────────────────

    public GameSession getOwnedSession(UUID sessionId, String playerId) {
        GameSession session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Сессия не найдена"));
        if (!session.getPlayerId().equals(playerId)) {
            throw new SecurityException("Сессия принадлежит другому игроку");
        }
        return session;
    }

    private SessionStateDto toSessionStateDto(GameSession session) {
        SessionStateDto dto = new SessionStateDto();
        dto.setSessionId(session.getId());
        dto.setPlayerId(session.getPlayerId());
        JsonNode state = session.getCurrentState();
        dto.setQuestId(state.path("current_quest_id").asText());
        dto.setStatus(state.path("status").asText());

        SessionStateDto.InterviewProgress ip = new SessionStateDto.InterviewProgress();
        ip.setQuestionsAsked(
                objectMapper.convertValue(state.path("interview").path("selected_questions"), List.class));
        ip.setBriefFieldsFilled(
                objectMapper.convertValue(state.path("interview").path("brief_fields_filled"), List.class));
        dto.setInterviewProgress(ip);

        SessionStateDto.NavigatorProgress np = new SessionStateDto.NavigatorProgress();
        JsonNode nav = state.path("navigator");
        np.setCurrentNode(nav.path("current_node").asText(null));
        np.setVisitedNodes(objectMapper.convertValue(nav.path("visited_nodes"), List.class));
        np.setVisitedSources(objectMapper.convertValue(nav.path("visited_sources"), List.class));
        np.setLearnedTools(objectMapper.convertValue(nav.path("learned_tools"), List.class));
        np.setLearnedRisks(objectMapper.convertValue(nav.path("learned_risks"), List.class));
        np.setLearnedNeutralizers(objectMapper.convertValue(nav.path("learned_neutralizers"), List.class));
        dto.setNavigatorProgress(np);

        return dto;


    }

    /**
     * Получить квест по id — используется PlannerService
     */
    public QuestTemplate getQuestById(String questId) {
        return questRepo.findById(questId)
                .orElseThrow(() -> new IllegalArgumentException("Квест не найден: " + questId));
    }

    /**
     * Сохранить сессию — используется PlannerService
     */
    public void saveSession(GameSession session) {
        sessionRepo.save(session);
    }
}
