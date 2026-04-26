-- 1. УДАЛЯЕМ СТАРЫЕ ТАБЛИЦЫ (чтобы не было конфликтов имен и данных)
DROP TABLE IF EXISTS player_states CASCADE;
DROP TABLE IF EXISTS dialogues CASCADE;
DROP TABLE IF EXISTS quest_templates CASCADE;
DROP TABLE IF EXISTS world_entities CASCADE;


CREATE TABLE world_entities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_type VARCHAR(50),
    name VARCHAR(100),
    properties JSONB
);

CREATE TABLE quest_templates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    quest_name VARCHAR(255) NOT NULL,
    giver_id UUID REFERENCES world_entities(id),
    quest_logic JSONB NOT NULL
);

CREATE TABLE dialogues (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    quest_id UUID REFERENCES quest_templates(id),
    dialogue_tree JSONB NOT NULL
);

CREATE TABLE player_states (
    player_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    active_quests UUID[],
    progress_data JSONB,
    inventory JSONB
);



--NPC
INSERT INTO world_entities (id, entity_type, name, properties)
VALUES ('a1b2c3d4-e5f6-7890-abcd-123456789001', 'NPC', 'Mayor of Rudny', '{"role": "Giver"}');

--Квест
INSERT INTO quest_templates (id, quest_name, giver_id, quest_logic)
VALUES ('c3d4e5f6-a7b8-9012-cdef-345678901223', 'Bridge Restoration', 'a1b2c3d4-e5f6-7890-abcd-123456789001',
'{"tasks": [{"goal": "Build it"}], "rewards": {"gold": 100}}');

--Прогресс
INSERT INTO player_states (player_id, active_quests, progress_data)
VALUES (gen_random_uuid(), -- функция генерации
        '{"c3d4e5f6-a7b8-9012-cdef-345678901223"}',
        '{"status": "started"}');