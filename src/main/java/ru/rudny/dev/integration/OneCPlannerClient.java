
package ru.rudny.dev.integration;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OneCPlannerClient {

    private final RestTemplate restTemplate;

    // application.properties:
    //   onec.url=http://localhost/qs
    //   onec.user=java_integration
    //   onec.password=secret
    @Value("${onec.url}")
    private String baseUrl;

    @Value("${onec.user}")
    private String user;

    @Value("${onec.password}")
    private String password;

    // ── 1. Создать сессию планировщика в 1С ──────────────────────────────────
    // Передаём данные квеста → 1С создаёт документы Квест + Бриф + Планировщик
    // → возвращает ID документа Планировщика в 1С
    public CreateSessionResponse createPlannerSession(CreateSessionRequest request) {
        String url = baseUrl + "/planner/create";
        HttpEntity<CreateSessionRequest> entity = new HttpEntity<>(request, authHeaders());

        log.info("Создание сессии планировщика в 1С, questId={}", request.getQuestId());
        ResponseEntity<CreateSessionResponse> resp =
                restTemplate.postForEntity(url, entity, CreateSessionResponse.class);

        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
            throw new OneCIntegrationException("1С вернула ошибку при создании сессии: " + resp.getStatusCode());
        }
        return resp.getBody();
    }

    // ── 2. Запустить верификацию (кнопка "Проверить выполнение") ─────────────
    // 1С прогоняет алгоритм: Планировщик → Бриф → Квест
    // и возвращает статус каждой культуры + итоговый вердикт
    public VerifyResponse verifySchedule(String onecSessionId) {
        String url = baseUrl + "/planner/verify";
        VerifyRequest req = new VerifyRequest(onecSessionId);
        HttpEntity<VerifyRequest> entity = new HttpEntity<>(req, authHeaders());

        log.info("Запуск верификации в 1С, onecSessionId={}", onecSessionId);
        ResponseEntity<VerifyResponse> resp =
                restTemplate.postForEntity(url, entity, VerifyResponse.class);

        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
            throw new OneCIntegrationException("1С вернула ошибку при верификации: " + resp.getStatusCode());
        }
        return resp.getBody();
    }

    // ── 3. Получить текущее состояние расписания ──────────────────────────────
    // Используется чтобы синхронизировать состояние между 1С и Java БД
    public ScheduleStateResponse getScheduleState(String onecSessionId) {
        String url = baseUrl + "/planner/state?sessionId=" + onecSessionId;
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());

        ResponseEntity<ScheduleStateResponse> resp =
                restTemplate.exchange(url, HttpMethod.GET, entity, ScheduleStateResponse.class);

        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
            throw new OneCIntegrationException("Не удалось получить состояние из 1С");
        }
        return resp.getBody();
    }

    // ── Basic Auth для 1С ─────────────────────────────────────────────────────
    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String creds = user + ":" + password;
        String encoded = Base64.getEncoder().encodeToString(creds.getBytes(StandardCharsets.UTF_8));
        headers.set(HttpHeaders.AUTHORIZATION, "Basic " + encoded);
        return headers;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  DTO — структуры запросов и ответов
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Запрос на создание сессии планировщика
     */
    @Data
    public static class CreateSessionRequest {
        @JsonProperty("quest_id")
        private String questId;           // "quest1"

        @JsonProperty("session_id")
        private String sessionId;         // UUID нашей game_session

        @JsonProperty("workers")
        private List<WorkerDto> workers;  // доступные работники

        @JsonProperty("goals")
        private List<GoalDto> goals;      // цели (культуры + объём + дедлайн)

        @JsonProperty("tools")
        private List<String> tools;       // ID инструментов из инвентаря
    }

    @Data
    public static class WorkerDto {
        private String id;
        private String name;
        @JsonProperty("effectiveness_coeff")
        private double effectivenessCoeff;
    }

    @Data
    public static class GoalDto {
        private String id;           // "task1"
        private String name;         // "Картошка"
        private int target;          // 120
        @JsonProperty("day_limit")
        private int dayLimit;        // 1
    }

    /**
     * Ответ после создания сессии
     */
    @Data
    public static class CreateSessionResponse {
        @JsonProperty("onec_session_id")
        private String onecSessionId;    // GUID документа Планировщика в 1С

        @JsonProperty("planner_url")
        private String plannerUrl;       // URL для открытия планировщика в браузере (тонкий клиент 1С)
    }

    /**
     * Запрос верификации
     */
    @Data
    @RequiredArgsConstructor
    public static class VerifyRequest {
        @JsonProperty("onec_session_id")
        private final String onecSessionId;
    }

    /**
     * Ответ верификации — главный результат работы планировщика
     */
    @Data
    public static class VerifyResponse {
        @JsonProperty("quest_passed")
        private boolean questPassed;             // итоговый вердикт

        @JsonProperty("goals")
        private List<GoalResult> goals;          // детализация по культурам

        @JsonProperty("total_collected")
        private int totalCollected;

        @JsonProperty("total_target")
        private int totalTarget;
    }

    @Data
    public static class GoalResult {
        @JsonProperty("goal_id")
        private String goalId;                   // "task1"

        @JsonProperty("culture_name")
        private String cultureName;              // "Картошка"

        // Статусы из документации 1С:
        // SUCCESS | FAILED_DEADLINE | FAILED_ANNULLED | FAILED_SHORTAGE
        private String status;

        @JsonProperty("collected_on_time")
        private int collectedOnTime;

        @JsonProperty("collected_late")
        private int collectedLate;

        @JsonProperty("annulled_volume")
        private int annulledVolume;

        private String message;
    }

    /**
     * Состояние расписания (для синхронизации в БД)
     */
    @Data
    public static class ScheduleStateResponse {
        @JsonProperty("schedule_items")
        private List<ScheduleItem> scheduleItems;
    }

    @Data
    public static class ScheduleItem {
        @JsonProperty("worker_id")
        private String workerId;

        @JsonProperty("goal_id")
        private String goalId;

        @JsonProperty("day")
        private int day;

        @JsonProperty("start_time")
        private String startTime;   // "08:00"

        @JsonProperty("end_time")
        private String endTime;     // "14:00"

        @JsonProperty("tool_id")
        private String toolId;

        private int volume;
    }

    // ── Исключение интеграции ─────────────────────────────────────────────────
    public static class OneCIntegrationException extends RuntimeException {
        public OneCIntegrationException(String msg) {
            super(msg);
        }
    }
}