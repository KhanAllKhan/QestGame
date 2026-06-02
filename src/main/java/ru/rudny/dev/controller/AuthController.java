
package ru.rudny.dev.controller;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.rudny.dev.security.JwtUtil;
import ru.rudny.dev.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    /**
     * Регистрация нового игрока.
     * <p>
     * POST /api/auth/register
     * { "player_id": "player1", "password": "qwerty" }
     * <p>
     * → { "token": "eyJ..." }
     */
    @PostMapping("/register")
    public ResponseEntity<TokenResponse> register(@RequestBody AuthRequest req) {
        authService.register(req.getPlayerId(), req.getPassword());
        String token = jwtUtil.generate(req.getPlayerId());
        return ResponseEntity.ok(new TokenResponse(token));
    }

    /**
     * Вход существующего игрока.
     * <p>
     * POST /api/auth/login
     * { "player_id": "player1", "password": "qwerty" }
     * <p>
     * → { "token": "eyJ..." }
     */
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody AuthRequest req) {
        authService.verify(req.getPlayerId(), req.getPassword());
        String token = jwtUtil.generate(req.getPlayerId());
        return ResponseEntity.ok(new TokenResponse(token));
    }

    // ── DTO ──────────────────────────────────────────────────────────────────

    @Data
    public static class AuthRequest {
        private String playerId;
        private String password;
    }

    @Data
    @RequiredArgsConstructor
    public static class TokenResponse {
        private final String token;
    }
}