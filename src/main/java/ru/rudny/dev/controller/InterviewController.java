// ─────────────────────────────────────────────────────────────────────────────
// Файл: controller/InterviewController.java
//
// GET  /api/interview/{sessionId}/questions   — получить дерево вопросов
// POST /api/interview/{sessionId}/ask         — задать вопрос, получить ответ
// GET  /api/interview/{sessionId}/brief       — получить текущий бриф
// POST /api/interview/{sessionId}/brief       — подтвердить поле брифа
// ─────────────────────────────────────────────────────────────────────────────
package ru.rudny.dev.controller;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.rudny.dev.dto.BriefDto;
import ru.rudny.dev.dto.InterviewStateDto;
import ru.rudny.dev.dto.QuestionAnswerDto;
import ru.rudny.dev.service.InterviewService;

import java.util.UUID;

@RestController
@RequestMapping("/api/interview")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    /**
     * Получить дерево вопросов для интерфейса интервью.
     * Возвращает только вопросы level=1 (корневые) и уже заданные.
     * Дочерние вопросы (level=2) открываются после выбора родителя.
     *
     * GET /api/interview/{sessionId}/questions
     *
     * → {
     *     "asked": ["q1", "q3"],
     *     "available": [
     *       { "id": "q1", "text": "Для кого мы выполняем работу?", "level": 1 },
     *       { "id": "q3", "text": "Что это за место?",             "level": 1 },
     *       ...
     *     ]
     *   }
     */
    @GetMapping("/{sessionId}/questions")
    public ResponseEntity<InterviewStateDto> getQuestions(
            @PathVariable UUID sessionId,
            @AuthenticationPrincipal String playerId) {
        return ResponseEntity.ok(interviewService.getInterviewState(sessionId, playerId));
    }

    /**
     * Задать вопрос — игрок выбрал вопрос из списка.
     * Сервер возвращает ответ NPC и обновляет бриф если вопрос correct/incorrect.
     *
     * POST /api/interview/{sessionId}/ask
     * { "question_id": "q1" }
     *
     * → {
     *     "question_id":  "q1",
     *     "answer_text":  "Эту работу вы выполняете для меня и сына...",
     *     "type":         "correct",
     *     "brief_updated": true,
     *     "new_brief_fields": ["field1"],
     *     "unlocked_questions": ["q2"]   // дочерние вопросы которые теперь доступны
     *   }
     */
    @PostMapping("/{sessionId}/ask")
    public ResponseEntity<QuestionAnswerDto> askQuestion(
            @PathVariable UUID sessionId,
            @RequestBody AskRequest req,
            @AuthenticationPrincipal String playerId) {
        return ResponseEntity.ok(
                interviewService.askQuestion(sessionId, req.getQuestionId(), playerId));
    }

    /**
     * Получить текущее состояние брифа.
     *
     * GET /api/interview/{sessionId}/brief
     *
     * → {
     *     "fields": [
     *       { "id": "field1", "text": "Фермер, Сын фермера", "type": "stakeholder", "confirmed": true },
     *       { "id": "field3", "text": "Ферма", "type": "location", "confirmed": true },
     *       ...
     *     ]
     *   }
     */
    @GetMapping("/{sessionId}/brief")
    public ResponseEntity<BriefDto> getBrief(
            @PathVariable UUID sessionId,
            @AuthenticationPrincipal String playerId) {
        return ResponseEntity.ok(interviewService.getBrief(sessionId, playerId));
    }

    /**
     * Игрок подтверждает поле брифа (отмечает как "учтено").
     *
     * POST /api/interview/{sessionId}/brief
     * { "field_id": "field1" }
     *
     * → { "field_id": "field1", "confirmed": true }
     */
    @PostMapping("/{sessionId}/brief")
    public ResponseEntity<BriefFieldConfirmDto> confirmBriefField(
            @PathVariable UUID sessionId,
            @RequestBody BriefFieldRequest req,
            @AuthenticationPrincipal String playerId) {
        interviewService.confirmBriefField(sessionId, req.getFieldId(), playerId);
        return ResponseEntity.ok(new BriefFieldConfirmDto(req.getFieldId(), true));
    }

    // ── DTO ──────────────────────────────────────────────────────────────────

    @Data
    public static class AskRequest {
        private String questionId;
    }

    @Data
    public static class BriefFieldRequest {
        private String fieldId;
    }

    @Data
    @RequiredArgsConstructor
    public static class BriefFieldConfirmDto {
        private final String fieldId;
        private final boolean confirmed;
    }
}