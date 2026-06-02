package ru.rudny.dev.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rudny.dev.dto.BriefDto;
import ru.rudny.dev.dto.InterviewStateDto;
import ru.rudny.dev.dto.QuestionAnswerDto;
import ru.rudny.dev.model.GameSession;
import ru.rudny.dev.model.QuestTemplate;
import ru.rudny.dev.repository.GameSessionRepository;
import ru.rudny.dev.repository.QuestTemplateRepository;

import java.util.*;
import java.util.stream.StreamSupport;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private final GameSessionRepository sessionRepo;
    private final QuestTemplateRepository questRepo;
    private final QuestService questService;
    private final ObjectMapper objectMapper;

    /** Получить состояние интервью: какие вопросы заданы, какие доступны */
    public InterviewStateDto getInterviewState(UUID sessionId, String playerId) {
        GameSession session = questService.getOwnedSession(sessionId, playerId);
        JsonNode questContent = getQuestContent(session);
        JsonNode questions = questContent.path("interview").path("questions");

        List<String> asked = asStringList(session.getCurrentState()
                .path("interview").path("selected_questions"));

        InterviewStateDto dto = new InterviewStateDto();
        dto.setAsked(asked);

        List<InterviewStateDto.QuestionDto> available = new ArrayList<>();
        for (JsonNode q : questions) {
            String parentId = q.path("parent_id").isNull() ? null : q.path("parent_id").asText();
            int level = q.path("level").asInt();

            // Показываем вопрос если:
            // - level=1 (корневой) — всегда виден
            // - level=2 — только если родитель уже задан
            boolean visible = level == 1 || (parentId != null && asked.contains(parentId));
            if (!visible) continue;

            InterviewStateDto.QuestionDto qdto = new InterviewStateDto.QuestionDto();
            qdto.setId(q.path("id").asText());
            qdto.setText(q.path("question_text").asText());
            qdto.setLevel(level);
            qdto.setParentId(parentId);
            qdto.setAlreadyAsked(asked.contains(q.path("id").asText()));
            available.add(qdto);
        }
        dto.setAvailable(available);
        return dto;
    }

    /** Задать вопрос — получить ответ и обновить бриф */
    @Transactional
    public QuestionAnswerDto askQuestion(UUID sessionId, String questionId, String playerId) {
        GameSession session = questService.getOwnedSession(sessionId, playerId);
        JsonNode questContent = getQuestContent(session);

        // Найти вопрос в шаблоне
        JsonNode question = findQuestion(questContent, questionId);
        if (question == null) {
            throw new IllegalArgumentException("Вопрос не найден: " + questionId);
        }

        List<String> asked = asStringList(
                session.getCurrentState().path("interview").path("selected_questions"));
        if (asked.contains(questionId)) {
            throw new IllegalStateException("Этот вопрос уже задан");
        }

        // Обновляем selected_questions в JSONB
        ObjectNode state = (ObjectNode) session.getCurrentState();
        ArrayNode askedArr = (ArrayNode) state.path("interview").path("selected_questions");
        askedArr.add(questionId);

        // Если вопрос correct/incorrect — добавляем поля в бриф
        String type = question.path("type").asText();
        List<String> newFields = new ArrayList<>();

        if (!"without_inf".equals(type)) {
            List<String> briefInfoIds = asStringList(question.path("brief_info"));
            JsonNode briefInfoList = questContent.path("interview").path("brief_info");
            ArrayNode filledArr = (ArrayNode) state.path("interview").path("brief_fields_filled");

            for (String infoId : briefInfoIds) {
                if ("none".equals(infoId)) continue;
                // Найти binding_fields для этой brief_info
                for (JsonNode info : briefInfoList) {
                    if (info.path("id").asText().equals(infoId)) {
                        for (JsonNode fieldId : info.path("binding_fields")) {
                            String fid = fieldId.asText();
                            if (!"none".equals(fid)) {
                                filledArr.add(fid);
                                newFields.add(fid);
                            }
                        }
                    }
                }
            }
        }

        sessionRepo.save(session);

        // Собираем разблокированные дочерние вопросы
        List<String> unlocked = findUnlockedChildren(questContent, questionId);

        QuestionAnswerDto dto = new QuestionAnswerDto();
        dto.setQuestionId(questionId);
        dto.setAnswerText(question.path("answer_text").asText());
        dto.setType(type);
        dto.setBriefUpdated(!newFields.isEmpty());
        dto.setNewBriefFields(newFields);
        dto.setUnlockedQuestions(unlocked);
        return dto;
    }

    /** Получить текущий бриф */
    public BriefDto getBrief(UUID sessionId, String playerId) {
        GameSession session = questService.getOwnedSession(sessionId, playerId);
        JsonNode questContent = getQuestContent(session);
        JsonNode allFields = questContent.path("interview").path("brief_fields");

        List<String> filled = asStringList(
                session.getCurrentState().path("interview").path("brief_fields_filled"));

        BriefDto dto = new BriefDto();
        List<BriefDto.BriefFieldDto> fields = new ArrayList<>();
        for (JsonNode f : allFields) {
            String fid = f.path("id").asText();
            if (!filled.contains(fid)) continue; // показываем только заполненные

            BriefDto.BriefFieldDto fdto = new BriefDto.BriefFieldDto();
            fdto.setId(fid);
            fdto.setText(f.path("text").asText());
            fdto.setType(f.path("type").asText());
            fdto.setConfirmed(true);
            // is_true намеренно скрыт — клиент не знает правильно ли он ответил
            fields.add(fdto);
        }
        dto.setFields(fields);
        return dto;
    }

    /** Подтвердить поле брифа (уже просто сохранено — метод для явного UI-действия) */
    @Transactional
    public void confirmBriefField(UUID sessionId, String fieldId, String playerId) {
        // Поля уже добавляются автоматически при askQuestion.
        // Этот метод нужен если UI требует явного подтверждения игроком.
        questService.getOwnedSession(sessionId, playerId); // просто проверяем доступ
    }

    // ── Вспомогательные ──────────────────────────────────────────────────────

    private JsonNode getQuestContent(GameSession session) {
        String questId = session.getCurrentState().path("current_quest_id").asText();
        QuestTemplate quest = questRepo.findById(questId)
                .orElseThrow(() -> new IllegalStateException("Квест не найден"));
        return quest.getContent();
    }

    private JsonNode findQuestion(JsonNode content, String questionId) {
        for (JsonNode q : content.path("interview").path("questions")) {
            if (q.path("id").asText().equals(questionId)) return q;
        }
        return null;
    }

    private List<String> findUnlockedChildren(JsonNode content, String parentId) {
        List<String> result = new ArrayList<>();
        for (JsonNode q : content.path("interview").path("questions")) {
            if (parentId.equals(q.path("parent_id").asText(null))) {
                result.add(q.path("id").asText());
            }
        }
        return result;
    }

    private List<String> asStringList(JsonNode node) {
        return StreamSupport.stream(node.spliterator(), false)
                .map(JsonNode::asText).toList();
    }
}