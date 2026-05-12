package ru.rudny.dev.repository;

import ru.rudny.dev.model.GameAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface GameAnalyticsRepository extends JpaRepository<GameAnalytics, Long> {
    List<GameAnalytics> findBySessionId(UUID sessionId);
}