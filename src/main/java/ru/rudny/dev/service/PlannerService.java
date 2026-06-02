package ru.rudny.dev.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rudny.dev.integration.OneCPlannerClient;
import ru.rudny.dev.integration.OneCPlannerClient.*;
import ru.rudny.dev.model.GameAnalytics;
import ru.rudny.dev.model.GameSession;
import ru.rudny.dev.model.WorldEntity;
import ru.rudny.dev.repository.GameAnalyticsRepository;
import ru.rudny.dev.repository.WorldEntityRepository;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlannerService {

    private final QuestService questService;
    private final GameAnalyticsRepository analyticsRepo;
    private final WorldEntityRepository worldRepo;
    private final OneCPlannerClient oneCClient;
    private final ObjectMapper objectMapper;

    @Value("${onec.enabled:false}")
    private boolean oneCEnabled;

    // ── Статус интеграции ─────────────────────────────────────────────────────
    public Map<String, Object> getIntegrationStatus() {
        if (!oneCEnabled) {
            return Map.of(
                    "onec_enabled", false,
                    "status",       "NOT_CONFIGURED",
                    "message",      "Установите onec.enabled=true когда 1С будет готова"
            );
        }
        try {
            oneCClient.getScheduleState("ping");
            return Map.of("onec_enabled", true, "status", "OK");
        } catch (Exception e) {
            // любой ответ от 1С (даже 404) значит сервер живой
            if (e.getMessage() != null && e.getMessage().contains("Connection refused")) {
                return Map.of("onec_enabled", true, "status", "UNREACHABLE",
                        "error", "1С недоступна: " + e.getMessage());
            }
            return Map.of("onec_enabled", true, "status", "OK");
        }
    }

    // ── Открыть планировщик ───────────────────────────────────────────────────
    @Transactional
    public Map<String, Object> openPlanner(UUID sessionId, String playerId) {
        GameSession session = questService.getOwnedSession(sessionId, playerId);

        if (!oneCEnabled) {
            log.info("onec.enabled=false — возвращаем заглушку для сессии {}", sessionId);
            return Map.of(
                    "onec_available", false,
                    "session_id",     sessionId.toString(),
                    "message",        "Планировщик 1С ещё не подключён. Ожидайте интеграции."
            );
        }

        String questId = session.getCurrentState().path("current_quest_id").asText();
        var quest = questService.getQuestById(questId);
        var req = buildCreateRequest(session, quest);
        var resp = oneCClient.createPlannerSession(req);

        ObjectNode state = (ObjectNode) session.getCurrentState();
        ObjectNode plannerNode = objectMapper.createObjectNode();
        plannerNode.put("onec_session_id", resp.getOnecSessionId());
        plannerNode.put("status", "in_progress");
        state.set("planner_session", plannerNode);
        questService.saveSession(session);

        log.info("Планировщик открыт, onecId={}", resp.getOnecSessionId());
        return Map.of(
                "onec_available",  true,
                "onec_session_id", resp.getOnecSessionId(),
                "planner_url",     resp.getPlannerUrl()
        );
    }

    // ── Верификация ───────────────────────────────────────────────────────────
    @Transactional
    public VerifyResponse verify(UUID sessionId, String playerId) {
        GameSession session = questService.getOwnedSession(sessionId, playerId);

        if (!oneCEnabled) {
            log.info("onec.enabled=false — возвращаем мок верификации");
            return buildMockVerifyResponse();
        }

        String onecSessionId = session.getCurrentState()
                .path("planner_session").path("onec_session_id").asText(null);
        if (onecSessionId == null) {
            throw new IllegalStateException("Планировщик не открыт для сессии " + sessionId);
        }

        VerifyResponse result = oneCClient.verifySchedule(onecSessionId);

        GameAnalytics analytics = new GameAnalytics();
        analytics.setSessionId(sessionId);
        analytics.setMetrics(objectMapper.valueToTree(result));
        analyticsRepo.save(analytics);

        ObjectNode state = (ObjectNode) session.getCurrentState();
        ((ObjectNode) state.path("planner_session"))
                .put("status", result.isQuestPassed() ? "passed" : "failed");
        questService.saveSession(session);

        return result;
    }

    // ── Вспомогательные ──────────────────────────────────────────────────────

    private CreateSessionRequest buildCreateRequest(GameSession session,
                                                    ru.rudny.dev.model.QuestTemplate quest) {
        CreateSessionRequest req = new CreateSessionRequest();
        req.setQuestId(quest.getId());
        req.setSessionId(session.getId().toString());

        List<WorldEntity> workers = worldRepo.findByEntityType("worker");
        req.setWorkers(workers.stream().map(w -> {
            WorkerDto dto = new WorkerDto();
            dto.setId(w.getId());
            dto.setName(w.getProperties().path("name").asText());
            dto.setEffectivenessCoeff(
                    w.getProperties().path("effectiveness_coeff").asDouble(1.0));
            return dto;
        }).toList());

        List<GoalDto> goals = new ArrayList<>();
        for (var task : quest.getContent().path("planner").path("tasks")) {
            GoalDto g = new GoalDto();
            g.setId(task.path("id").asText());
            g.setName(task.path("name").asText());
            g.setTarget(task.path("target").asInt());
            g.setDayLimit(task.path("day_limit").asInt());
            goals.add(g);
        }
        req.setGoals(goals);

        List<String> tools = new ArrayList<>();
        session.getCurrentState().path("inventory").forEach(item -> {
            if ("tool".equals(item.path("type").asText())) {
                tools.add(item.path("item_id").asText());
            }
        });
        req.setTools(tools);

        return req;
    }

    private VerifyResponse buildMockVerifyResponse() {
        VerifyResponse mock = new VerifyResponse();
        mock.setQuestPassed(false);
        mock.setTotalCollected(0);
        mock.setTotalTarget(330);

        GoalResult g = new GoalResult();
        g.setGoalId("task1");
        g.setCultureName("Картошка");
        g.setStatus("NOT_PLANNED");
        g.setMessage("1С не подключена — результат недоступен");
        mock.setGoals(List.of(g));

        return mock;
    }
}