// ─────────────────────────────────────────────────────────────────────────────
// Файл: controller/NavigatorController.java
//
// GET  /api/navigator/{sessionId}/map          — получить карту (узлы + рёбра + районы)
// POST /api/navigator/{sessionId}/move         — переместиться в узел
// GET  /api/navigator/{sessionId}/sources      — источники доступные в текущем узле
// POST /api/navigator/{sessionId}/visit        — посетить источник информации
// GET  /api/navigator/{sessionId}/inventory    — инструменты и нейтрализаторы игрока
// ─────────────────────────────────────────────────────────────────────────────
package ru.rudny.dev.controller;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.rudny.dev.dto.InventoryDto;
import ru.rudny.dev.dto.MapDto;
import ru.rudny.dev.dto.MoveResultDto;
import ru.rudny.dev.dto.VisitResultDto;
import ru.rudny.dev.service.NavigatorService;

import java.util.UUID;

@RestController
@RequestMapping("/api/navigator")
@RequiredArgsConstructor
public class NavigatorController {

    private final NavigatorService navigatorService;

    /**
     * Получить карту города для отображения.
     * Включает узлы, рёбра между ними, районы и текущую позицию игрока.
     *
     * GET /api/navigator/{sessionId}/map
     *
     * → {
     *     "current_node": "n1",
     *     "visited_nodes": ["n1"],
     *     "nodes": [
     *       { "id": "n1", "district_id": "district1", "has_source": true },
     *       { "id": "n2", "district_id": "district1", "has_source": false }
     *     ],
     *     "edges": [
     *       { "from": "n1", "to": "n2", "type": "road", "blocked": false }
     *     ],
     *     "districts": [
     *       { "id": "district1", "name": "Богатый район", "description": "..." }
     *     ]
     *   }
     */
    @GetMapping("/{sessionId}/map")
    public ResponseEntity<MapDto> getMap(
            @PathVariable UUID sessionId,
            @AuthenticationPrincipal String playerId) {
        return ResponseEntity.ok(navigatorService.getMap(sessionId, playerId));
    }

    /**
     * Переместиться в соседний узел.
     * Сервер проверяет: существует ли ребро, не заблокировано ли оно событием.
     * Может сработать случайное событие (карета, собаки, упавшие деревья).
     *
     * POST /api/navigator/{sessionId}/move
     * { "to_node": "n2" }
     *
     * → {
     *     "success": true,
     *     "current_node": "n2",
     *     "time_spent_minutes": 0,
     *     "event": {                          // null если события не было
     *       "id": "e1",
     *       "name": "Карета",
     *       "description": "...",
     *       "effect": "move_acceleration"
     *     }
     *   }
     */
    @PostMapping("/{sessionId}/move")
    public ResponseEntity<MoveResultDto> move(
            @PathVariable UUID sessionId,
            @RequestBody MoveRequest req,
            @AuthenticationPrincipal String playerId) {
        return ResponseEntity.ok(navigatorService.move(sessionId, req.getToNode(), playerId));
    }

    /**
     * Получить источники информации в текущем узле.
     *
     * GET /api/navigator/{sessionId}/sources
     *
     * → {
     *     "sources": [
     *       {
     *         "id": "is1",
     *         "name": "Библиотека",
     *         "description": "...",
     *         "type": "tools",
     *         "time_minutes": 90,
     *         "already_visited": false
     *       }
     *     ]
     *   }
     */
    @GetMapping("/{sessionId}/sources")
    public ResponseEntity<SourcesDto> getSources(
            @PathVariable UUID sessionId,
            @AuthenticationPrincipal String playerId) {
        return ResponseEntity.ok(navigatorService.getSourcesAtCurrentNode(sessionId, playerId));
    }

    /**
     * Посетить источник информации.
     * Игрок получает инструменты или нейтрализаторы в инвентарь.
     * Тратится время.
     *
     * POST /api/navigator/{sessionId}/visit
     * { "source_id": "is1" }
     *
     * → {
     *     "source_id": "is1",
     *     "description": "Зайдя в библиотеку...",
     *     "time_spent_minutes": 90,
     *     "learned": {
     *       "tools": [
     *         { "id": "tool1", "name": "Лопата", "description": "...", "is_true": true }
     *       ],
     *       "risks": [],
     *       "neutralizers": []
     *     }
     *   }
     */
    @PostMapping("/{sessionId}/visit")
    public ResponseEntity<VisitResultDto> visitSource(
            @PathVariable UUID sessionId,
            @RequestBody VisitRequest req,
            @AuthenticationPrincipal String playerId) {
        return ResponseEntity.ok(navigatorService.visitSource(sessionId, req.getSourceId(), playerId));
    }

    /**
     * Получить инвентарь игрока (инструменты + нейтрализаторы).
     *
     * GET /api/navigator/{sessionId}/inventory
     *
     * → {
     *     "tools": [
     *       { "id": "tool1", "name": "Лопата", "is_true": true }
     *     ],
     *     "neutralizers": [
     *       { "id": "neutralizer1", "name": "Плащ" }
     *     ]
     *   }
     */
    @GetMapping("/{sessionId}/inventory")
    public ResponseEntity<InventoryDto> getInventory(
            @PathVariable UUID sessionId,
            @AuthenticationPrincipal String playerId) {
        return ResponseEntity.ok(navigatorService.getInventory(sessionId, playerId));
    }

    // ── DTO ──────────────────────────────────────────────────────────────────

    @Data
    public static class MoveRequest {
        private String toNode;
    }

    @Data
    public static class VisitRequest {
        private String sourceId;
    }

    @Data
    public static class SourcesDto {
        private java.util.List<ru.rudny.dev.dto.SourceDto> sources;
    }
}