package ru.rudny.dev.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "players")
@Data
public class Player {

    @Id
    private String id;                          // player_id — задаётся при регистрации

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;                // BCrypt хэш

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;
}
