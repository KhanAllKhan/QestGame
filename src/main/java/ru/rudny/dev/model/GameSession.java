package ru.rudny.dev.model;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/**
 * game_sessions — Save Game, текущее состояние игрока:
 *   активные квесты, прогресс интервью/навигатора/планировщика,
 *   инвентарь, завершённые квесты.
 *
 *  id            UUID        — PK сессии
 *  player_id     VARCHAR(50) — идентификатор игрока
 *  current_state JSONB       — полное дерево состояния
 */
@Entity
@Table(name = "game_sessions")
@Data
public class GameSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "player_id", nullable = false)
    private String playerId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "current_state", columnDefinition = "jsonb", nullable = false)
    private JsonNode currentState;
}