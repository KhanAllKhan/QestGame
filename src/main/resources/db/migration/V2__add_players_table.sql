-- =============================================================================
--  V2__add_players_table.sql
--  Таблица игроков для авторизации
-- =============================================================================

CREATE TABLE players (
    id           VARCHAR(50)  PRIMARY KEY,        -- player_id ("player1", "alice")
    password_hash VARCHAR(255) NOT NULL,           -- BCrypt хэш пароля
    created_at   TIMESTAMP    NOT NULL DEFAULT now(),
    last_login   TIMESTAMP
);

CREATE INDEX idx_players_id ON players(id);