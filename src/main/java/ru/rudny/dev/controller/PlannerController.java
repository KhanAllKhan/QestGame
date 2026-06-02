package ru.rudny.dev.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.rudny.dev.integration.OneCPlannerClient.VerifyResponse;
import ru.rudny.dev.service.PlannerService;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/planner")
@RequiredArgsConstructor
public class PlannerController {

    private final PlannerService plannerService;

    /** GET /api/planner/status — статус интеграции с 1С */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        return ResponseEntity.ok(plannerService.getIntegrationStatus());
    }

    /** POST /api/planner/open — открыть планировщик */
    @PostMapping("/open")
    public ResponseEntity<Map<String, Object>> openPlanner(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal String playerId) {
        UUID sessionId = UUID.fromString(body.get("session_id"));
        return ResponseEntity.ok(plannerService.openPlanner(sessionId, playerId));
    }

    /** POST /api/planner/verify — верификация */
    @PostMapping("/verify")
    public ResponseEntity<VerifyResponse> verify(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal String playerId) {
        UUID sessionId = UUID.fromString(body.get("session_id"));
        return ResponseEntity.ok(plannerService.verify(sessionId, playerId));
    }
}