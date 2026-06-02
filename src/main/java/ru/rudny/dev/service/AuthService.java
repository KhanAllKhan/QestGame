package ru.rudny.dev.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rudny.dev.model.Player;
import ru.rudny.dev.repository.PlayerRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PlayerRepository playerRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * Регистрация нового игрока.
     * Бросает исключение если player_id уже занят.
     */
    @Transactional
    public void register(String playerId, String rawPassword) {
        if (playerRepository.existsById(playerId)) {
            throw new IllegalArgumentException("Игрок уже существует: " + playerId);
        }

        Player player = new Player();
        player.setId(playerId);
        player.setPasswordHash(passwordEncoder.encode(rawPassword));
        player.setCreatedAt(LocalDateTime.now());

        playerRepository.save(player);
    }

    /**
     * Проверка логина и пароля.
     * Бросает исключение если игрок не найден или пароль неверный.
     * Обновляет last_login при успехе.
     */
    @Transactional
    public void verify(String playerId, String rawPassword) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Игрок не найден: " + playerId));

        if (!passwordEncoder.matches(rawPassword, player.getPasswordHash())) {
            throw new IllegalArgumentException("Неверный пароль");
        }

        player.setLastLogin(LocalDateTime.now());
        playerRepository.save(player);
    }
}