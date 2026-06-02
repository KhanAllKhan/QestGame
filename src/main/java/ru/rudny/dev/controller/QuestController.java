
package ru.rudny.dev.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.rudny.dev.dto.QuestDto;
import ru.rudny.dev.dto.SessionStateDto;
import ru.rudny.dev.service.QuestService;

import java.util.UUID;

@RestController
@RequestMapping("/api/quest")
@RequiredArgsConstructor
public class QuestController {

    private final QuestService questService;

    /**
     * Получить описание квеста и список стейкхолдеров для экрана "Квест".
     *
     * GET /api/quest/quest1
     * Headers: Authorization: Bearer <token>
     *
     * → { "id": "quest1", "description": "...", "stakeholders": [...] }
     */
    @GetMapping("/{questId}")
    public ResponseEntity<QuestDto> getQuest(@PathVariable String questId) {
        return ResponseEntity.ok(questService.getQuestInfo(questId));
    }

    /**
     * Начать квест — создаёт новую game_session для игрока.
     *
     * POST /api/quest/quest1/start
     * Headers: Authorization: Bearer <token>
     *
     * → { "session_id": "uuid", "quest_id": "quest1", "status": "in_progress" }
     */
    @PostMapping("/{questId}/start")
    public ResponseEntity<SessionStateDto> startQuest(
            @PathVariable String questId,
            @AuthenticationPrincipal String playerId) {  // playerId из JWT
        return ResponseEntity.ok(questService.startQuest(playerId, questId));
    }

    /**
     * Получить полное текущее состояние сессии.
     * Клиент вызывает при загрузке страницы чтобы восстановить прогресс.
     *
     * GET /api/quest/session/a1b2c3d4-...
     */
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<SessionStateDto> getSession(
            @PathVariable UUID sessionId,
            @AuthenticationPrincipal String playerId) {
        return ResponseEntity.ok(questService.getSession(sessionId, playerId));
    }
}