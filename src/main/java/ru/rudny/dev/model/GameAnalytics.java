package ru.rudny.dev.model;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/**
 * game_analytics — результаты прохождения:
 *   метрики интервью, навигатора, планировщика,
 *   детализация задач, риски, эффективность инструментов.
 *
 *  id         SERIAL — автоинкремент
 *  session_id UUID   — FK → game_sessions.id
 *  metrics    JSONB  — полное дерево метрик
 */
@Entity
@Table(name = "game_analytics")
@Data
public class GameAnalytics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_id")
    private UUID sessionId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private JsonNode metrics;
}