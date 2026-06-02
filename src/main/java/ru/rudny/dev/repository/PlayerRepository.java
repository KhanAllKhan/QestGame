package ru.rudny.dev.repository;

import ru.rudny.dev.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlayerRepository extends JpaRepository<Player, String> {
    // findById(playerId) уже есть в JpaRepository
}