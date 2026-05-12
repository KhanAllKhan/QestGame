-- =============================================================================
--  V1__init_schema_and_data.sql
--  Полная миграция: схема + все данные из документа "Структура JSON"
--  PostgreSQL + Flyway (положить в src/main/resources/db/migration/)
-- =============================================================================

-- ─── 0. СБРОС ────────────────────────────────────────────────────────────────
DROP TABLE IF EXISTS game_analytics  CASCADE;
DROP TABLE IF EXISTS game_sessions   CASCADE;
DROP TABLE IF EXISTS world_entities  CASCADE;
DROP TABLE IF EXISTS quest_templates CASCADE;


-- ─── 1. СХЕМА ────────────────────────────────────────────────────────────────

CREATE TABLE quest_templates (
    id      VARCHAR(50)  PRIMARY KEY,
    name    VARCHAR(255) NOT NULL,
    content JSONB        NOT NULL
);

CREATE TABLE world_entities (
    id          VARCHAR(50) PRIMARY KEY,
    entity_type VARCHAR(50) NOT NULL,
    properties  JSONB       NOT NULL
);

CREATE TABLE game_sessions (
    id            UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    player_id     VARCHAR(50) NOT NULL,
    current_state JSONB       NOT NULL
);

CREATE TABLE game_analytics (
    id         BIGSERIAL PRIMARY KEY,
    session_id UUID,
    metrics    JSONB NOT NULL
);

CREATE INDEX idx_world_entities_type ON world_entities(entity_type);
CREATE INDEX idx_game_sessions_player ON game_sessions(player_id);
CREATE INDEX idx_game_analytics_session ON game_analytics(session_id);


-- =============================================================================
--  2. QUEST TEMPLATES
-- =============================================================================

INSERT INTO quest_templates (id, name, content) VALUES (
'quest1',
'Помощь на ферме',
'{
  "description": "Фермер получил от предсказателя погоды предупреждение о том, что сезон дождей начнется раньше на несколько недель. Сам он не успеет собрать весь свой урожай до этого времени, а сын должен вскоре уехать на ярмарку с урожаем, часть из которого до сих пор не собрана. Нужна ваша помощь!",

  "interview": {
    "questions": [
      {"id":"q1",  "question_text":"Для кого мы выполняем эту работу?",      "type":"correct",      "level":1, "parent_id":null, "answer_text":"Эту работу вы выполняете для меня и сына. Сын повезет некоторые сельскохозяйственные культуры на ярмарку.", "brief_info":["inf1"]},
      {"id":"q2",  "question_text":"Ваша жена помогает вам на ферме?",        "type":"incorrect",    "level":2, "parent_id":"q1","answer_text":"Она не помогает на ферме, потому что занимается домашними делами.", "brief_info":["inf2"]},
      {"id":"q3",  "question_text":"Что это за место?",                       "type":"correct",      "level":1, "parent_id":null, "answer_text":"Это моя ферма — основное место выращивания сельскохозяйственных культур, которые мы продаем.", "brief_info":["inf3"]},
      {"id":"q4",  "question_text":"Какие культуры необходимо собрать?",      "type":"correct",      "level":1, "parent_id":null, "answer_text":"Нужно собрать: Картофель, томаты, кукуруза, тыквы, сафлор. Все культуры, кроме картошки нужно собрать за 4 дня. Картошку нужно собрать в первый день, потому что сын повезет ее на ярмарку.", "brief_info":["inf4"]},
      {"id":"q5",  "question_text":"Какие культуры сейчас востребованы?",    "type":"incorrect",    "level":2, "parent_id":"q4","answer_text":"Сейчас хорошо раскупают вербену, пшеницу, укроп, петрушку, салат. В среднем на их сбор уходит 3 дня. Они сейчас растут у меня, но я их не продаю.", "brief_info":["inf5"]},
      {"id":"q6",  "question_text":"Вы выращиваете огурцы?",                 "type":"without_inf",  "level":2, "parent_id":"q4","answer_text":"Да, но пока это направление только развивается, возможно в будущем мы начнем выращивать их на равне с другими культурами.", "brief_info":["none"]},
      {"id":"q7",  "question_text":"Куда нужно везти собранные культуры?",   "type":"incorrect",    "level":1, "parent_id":null, "answer_text":"Почти весь собранный урожай нужно будет отвезти на рынок, но это не твоя забота, потому что это сделает мой сын.", "brief_info":["inf6"]},
      {"id":"q8",  "question_text":"Важно ли собрать тыквы в первый день?",  "type":"without_inf",  "level":2, "parent_id":"q4","answer_text":"Нет, тыквы собирать в первый день не обязательно. Тыквы обладают хорошей сохранностью и могут дозревать после сбора.", "brief_info":["none"]},
      {"id":"q9",  "question_text":"У вас есть дети?",                       "type":"without_inf",  "level":1, "parent_id":null, "answer_text":"Да, в нашей семье растут двое детей — сын и дочь. Они растут в тесной связи с природой.", "brief_info":["none"]},
      {"id":"q10", "question_text":"Кто помогает вам на ферме?",             "type":"correct",      "level":2, "parent_id":"q9","answer_text":"В основном это мой сын. Он отвечает за уход за растениями, а также помощь в вопросах с техникой. Его можно назвать моим главным помощником.", "brief_info":["inf7"]},
      {"id":"q11", "question_text":"У вас есть дочь?",                       "type":"incorrect",    "level":2, "parent_id":"q9","answer_text":"Да, у меня есть дочь. Она пока слишком мала для полноценной работы.", "brief_info":["inf8"]},
      {"id":"q12", "question_text":"Расскажите о случаях получения травм на вашей ферме.", "type":"without_inf", "level":1, "parent_id":null, "answer_text":"За последние несколько лет на нашей ферме было зарегистрировано лишь несколько незначительных случаев. Чаще всего это лёгкие порезы рук.", "brief_info":["none"]}
    ],

    "brief_info": [
      {"id":"inf1", "text":"Заказчиками являются: фермер и сын фермера",                                             "type":"stakeholder", "binding_fields":["field1"]},
      {"id":"inf2", "text":"Заказчиками являются: жена фермера",                                                     "type":"stakeholder", "binding_fields":["field2"]},
      {"id":"inf3", "text":"Действующая локация — ферма",                                                            "type":"location",    "binding_fields":["field3"]},
      {"id":"inf4", "text":"Нужно собрать картошку за 1 день, а также тыкву, кукурузу, томаты и сафлор за 4 дня",  "type":"goal",        "binding_fields":["field4","field5","field6","field7","field8"]},
      {"id":"inf5", "text":"Нужно собрать вербену, пшеницу, петрушку, укроп, салат за 3 дня",                       "type":"goal",        "binding_fields":["field9","field10","field11","field12","field13"]},
      {"id":"inf6", "text":"Действующая локация — рынок",                                                            "type":"location",    "binding_fields":["field14"]},
      {"id":"inf7", "text":"При сборе урожая может помочь сын фермера",                                              "type":"workers",     "binding_fields":["field15"]},
      {"id":"inf8", "text":"При сборе урожая может помочь дочь фермера",                                             "type":"workers",     "binding_fields":["field16"]}
    ],

    "brief_fields": [
      {"id":"field1",  "text":"Фермер, Сын фермера", "is_true":true,  "type":"stakeholder", "affected_entities":["none"]},
      {"id":"field2",  "text":"Жена фермера",         "is_true":false, "type":"stakeholder", "affected_entities":["none"]},
      {"id":"field3",  "text":"Ферма",                "is_true":true,  "type":"location",    "affected_entities":["none"]},
      {"id":"field4",  "text":"Картошка — 1 день",    "is_true":true,  "type":"goal",        "affected_entities":["task1"]},
      {"id":"field5",  "text":"Тыква — 4 дня",        "is_true":true,  "type":"goal",        "affected_entities":["task2"]},
      {"id":"field6",  "text":"Томат — 4 дня",        "is_true":true,  "type":"goal",        "affected_entities":["task3"]},
      {"id":"field7",  "text":"Кукуруза — 4 дня",     "is_true":true,  "type":"goal",        "affected_entities":["task4"]},
      {"id":"field8",  "text":"Сафлор — 4 дня",       "is_true":true,  "type":"goal",        "affected_entities":["task5"]},
      {"id":"field9",  "text":"Вербена — 3 дня",      "is_true":false, "type":"goal",        "affected_entities":["task6"]},
      {"id":"field10", "text":"Пшеница — 3 дня",      "is_true":false, "type":"goal",        "affected_entities":["task7"]},
      {"id":"field11", "text":"Петрушка — 3 дня",     "is_true":false, "type":"goal",        "affected_entities":["task8"]},
      {"id":"field12", "text":"Укроп — 3 дня",        "is_true":false, "type":"goal",        "affected_entities":["task9"]},
      {"id":"field13", "text":"Салат — 3 дня",        "is_true":false, "type":"goal",        "affected_entities":["task10"]},
      {"id":"field14", "text":"Рынок",                "is_true":false, "type":"location",    "affected_entities":["none"]},
      {"id":"field15", "text":"Сын фермера",          "is_true":true,  "type":"workers",     "affected_entities":["none"]},
      {"id":"field16", "text":"Дочь фермера",         "is_true":false, "type":"workers",     "affected_entities":["none"]}
    ]
  },

  "navigator": {
    "nodes": [
      {"id":"n1", "district_id":["district1"]},
      {"id":"n2", "district_id":["district1"]}
    ],
    "edges": [
      {"from":"n1", "to":"n2", "type":"road"},
      {"from":"n2", "to":"n3", "type":"bridge"}
    ],
    "sources": [
      {"id":"is1", "name":"Библиотека",  "description":"Зайдя в библиотеку по дороге, вы ненадолго остановились почитать книги про фермерство. Теперь вы знаете что обычно фермеры используют: Лопату, Нож, Ведро, Мешок, Тачку.", "type":"tools",       "time":90, "resources":["tool1","tool2","tool3","tool4","tool5"]},
      {"id":"is2", "name":"Агроном",     "description":"Заглянув к местному агроному, вы получили ценную консультацию по сбору урожая. Теперь вы знаете, что для быстрого и правильного сбора особенно важны: Нож, Мешок.",     "type":"tools",       "time":60, "resources":["tool2","tool3"]},
      {"id":"is3", "name":"Рынок",       "description":"Оказавшись на рынке вы разговорились со старым торговцем. Теперь вы знаете, что для сбора пшеницы идеально подходит: Серп.",                                              "type":"tools",       "time":10, "resources":["tool6"]},
      {"id":"is4", "name":"Астролог",    "description":"Повстречав по дороге деревенского астролога, вы узнали, что главной проблемой для сбора культур окажутся: Солнце, Гравий, Дождь.",                                         "type":"neutralizer", "time":50, "resources":["risk1","neutralizer1","risk2","neutralizer2","risk3","neutralizer3"]},
      {"id":"is5", "name":"Прохожие",    "description":"Пообщавшись с местными прохожими, вы узнали народные приметы о погоде. Теперь вы знаете, что главной угрозой будет: Солнце.",                                             "type":"neutralizer", "time":15, "resources":["risk2","neutralizer2"]},
      {"id":"is6", "name":"Гадалка",     "description":"Оказавшись у гадалки, вы выслушали её туманные предсказания о судьбе. Это оказалось совершенно бесполезным.",                                                             "type":"neutralizer", "time":10, "resources":["none"]}
    ]
  },

  "planner": {
    "action_areas": [
      {"id":"action_area1", "name":"Ферма"}
    ],
    "tasks": [
      {"id":"task1",  "location_id":["loc2"], "object":"Картошка", "name":"Собрать картошку", "target":120, "day_limit":1},
      {"id":"task2",  "location_id":["loc2"], "object":"Тыквы",    "name":"Собрать тыквы",    "target":120, "day_limit":4},
      {"id":"task3",  "location_id":["loc3"], "object":"Томаты",   "name":"Собрать томаты",   "target":70,  "day_limit":4},
      {"id":"task4",  "location_id":["loc1"], "object":"Кукуруза", "name":"Собрать кукурузу", "target":90,  "day_limit":4},
      {"id":"task5",  "location_id":["loc1"], "object":"Сафлор",   "name":"Собрать сафлор",   "target":30,  "day_limit":4},
      {"id":"task6",  "location_id":["loc1"], "object":"Вербена",  "name":"Собрать вербену",  "target":20,  "day_limit":3},
      {"id":"task7",  "location_id":["loc2"], "object":"Пшеница",  "name":"Собрать пшеницу",  "target":20,  "day_limit":3},
      {"id":"task8",  "location_id":["loc2"], "object":"Петрушка", "name":"Собрать петрушку", "target":20,  "day_limit":3},
      {"id":"task9",  "location_id":["loc3"], "object":"Укроп",    "name":"Собрать укроп",    "target":20,  "day_limit":3},
      {"id":"task10", "location_id":["loc3"], "object":"Салат",    "name":"Собрать салат",    "target":20,  "day_limit":3}
    ],
    "subtasks": [
      {"id":"subtask1",  "task_id":["task1"], "name":"Копать",                    "order":1, "base_effectiveness":30, "is_use_capacity_tool":false},
      {"id":"subtask2",  "task_id":["task1"], "name":"Счищать землю",             "order":2, "base_effectiveness":30, "is_use_capacity_tool":false},
      {"id":"subtask3",  "task_id":["task1"], "name":"Собирать/Нести",            "order":3, "base_effectiveness":10, "is_use_capacity_tool":true},
      {"id":"subtask4",  "task_id":["task2"], "name":"Срезать",                   "order":1, "base_effectiveness":30, "is_use_capacity_tool":false},
      {"id":"subtask5",  "task_id":["task2"], "name":"Оборвать хвостики",         "order":2, "base_effectiveness":10, "is_use_capacity_tool":false},
      {"id":"subtask6",  "task_id":["task2"], "name":"Собирать/Нести",            "order":3, "base_effectiveness":10, "is_use_capacity_tool":true},
      {"id":"subtask7",  "task_id":["task3"], "name":"Срезать",                   "order":1, "base_effectiveness":30, "is_use_capacity_tool":false},
      {"id":"subtask8",  "task_id":["task3"], "name":"Собирать/Нести",            "order":2, "base_effectiveness":10, "is_use_capacity_tool":true},
      {"id":"subtask9",  "task_id":["task4"], "name":"Срывать",                   "order":1, "base_effectiveness":20, "is_use_capacity_tool":false},
      {"id":"subtask10", "task_id":["task4"], "name":"Оборвать листья у початков","order":2, "base_effectiveness":30, "is_use_capacity_tool":false},
      {"id":"subtask11", "task_id":["task4"], "name":"Собирать/Нести",            "order":3, "base_effectiveness":10, "is_use_capacity_tool":true},
      {"id":"subtask12", "task_id":["task5"], "name":"Срывать",                   "order":1, "base_effectiveness":20, "is_use_capacity_tool":false},
      {"id":"subtask13", "task_id":["task5"], "name":"Собирать/Нести",            "order":2, "base_effectiveness":10, "is_use_capacity_tool":true},
      {"id":"subtask14", "task_id":["task6"], "name":"Срывать",                   "order":1, "base_effectiveness":20, "is_use_capacity_tool":false},
      {"id":"subtask15", "task_id":["task6"], "name":"Собирать/Нести",            "order":2, "base_effectiveness":10, "is_use_capacity_tool":true},
      {"id":"subtask16", "task_id":["task7"], "name":"Срезать",                   "order":1, "base_effectiveness":30, "is_use_capacity_tool":false},
      {"id":"subtask17", "task_id":["task7"], "name":"Собирать/Нести",            "order":2, "base_effectiveness":10, "is_use_capacity_tool":true},
      {"id":"subtask18", "task_id":["task8"], "name":"Срывать",                   "order":1, "base_effectiveness":20, "is_use_capacity_tool":false},
      {"id":"subtask19", "task_id":["task8"], "name":"Собирать/Нести",            "order":2, "base_effectiveness":10, "is_use_capacity_tool":true},
      {"id":"subtask20", "task_id":["task9"], "name":"Срывать",                   "order":1, "base_effectiveness":20, "is_use_capacity_tool":false},
      {"id":"subtask21", "task_id":["task9"], "name":"Собирать/Нести",            "order":2, "base_effectiveness":10, "is_use_capacity_tool":true},
      {"id":"subtask22", "task_id":["task10"],"name":"Срывать",                   "order":1, "base_effectiveness":20, "is_use_capacity_tool":false},
      {"id":"subtask23", "task_id":["task10"],"name":"Собирать/Нести",            "order":2, "base_effectiveness":10, "is_use_capacity_tool":true}
    ],
    "subtask_tools": [
      {"subtask_id":"subtask1",  "tool_id":"tool1", "tool_true":true},
      {"subtask_id":"subtask1",  "tool_id":"tool7", "tool_true":false},
      {"subtask_id":"subtask2",  "tool_id":"tool7", "tool_true":true},
      {"subtask_id":"subtask4",  "tool_id":"tool2", "tool_true":true},
      {"subtask_id":"subtask4",  "tool_id":"tool6", "tool_true":false},
      {"subtask_id":"subtask4",  "tool_id":"tool7", "tool_true":false},
      {"subtask_id":"subtask5",  "tool_id":"tool7", "tool_true":true},
      {"subtask_id":"subtask7",  "tool_id":"tool2", "tool_true":true},
      {"subtask_id":"subtask7",  "tool_id":"tool6", "tool_true":false},
      {"subtask_id":"subtask7",  "tool_id":"tool7", "tool_true":false},
      {"subtask_id":"subtask9",  "tool_id":"tool7", "tool_true":true},
      {"subtask_id":"subtask10", "tool_id":"tool7", "tool_true":true},
      {"subtask_id":"subtask12", "tool_id":"tool7", "tool_true":true},
      {"subtask_id":"subtask14", "tool_id":"tool7", "tool_true":true},
      {"subtask_id":"subtask16", "tool_id":"tool6", "tool_true":true},
      {"subtask_id":"subtask16", "tool_id":"tool7", "tool_true":false},
      {"subtask_id":"subtask18", "tool_id":"tool7", "tool_true":true},
      {"subtask_id":"subtask20", "tool_id":"tool7", "tool_true":true},
      {"subtask_id":"subtask22", "tool_id":"tool7", "tool_true":true}
    ],
    "subtask_capacity_tools": [
      {"subtask_id":"subtask3",  "tool_id":"tool3", "capacity":100},
      {"subtask_id":"subtask3",  "tool_id":"tool4", "capacity":60},
      {"subtask_id":"subtask3",  "tool_id":"tool5", "capacity":100},
      {"subtask_id":"subtask3",  "tool_id":"tool7", "capacity":10},
      {"subtask_id":"subtask3",  "tool_id":"tool8", "capacity":30},
      {"subtask_id":"subtask6",  "tool_id":"tool3", "capacity":20},
      {"subtask_id":"subtask6",  "tool_id":"tool4", "capacity":5},
      {"subtask_id":"subtask6",  "tool_id":"tool5", "capacity":30},
      {"subtask_id":"subtask6",  "tool_id":"tool7", "capacity":1},
      {"subtask_id":"subtask6",  "tool_id":"tool8", "capacity":10},
      {"subtask_id":"subtask8",  "tool_id":"tool3", "capacity":100},
      {"subtask_id":"subtask8",  "tool_id":"tool4", "capacity":50},
      {"subtask_id":"subtask8",  "tool_id":"tool5", "capacity":200},
      {"subtask_id":"subtask8",  "tool_id":"tool7", "capacity":10},
      {"subtask_id":"subtask8",  "tool_id":"tool8", "capacity":70},
      {"subtask_id":"subtask11", "tool_id":"tool3", "capacity":70},
      {"subtask_id":"subtask11", "tool_id":"tool4", "capacity":30},
      {"subtask_id":"subtask11", "tool_id":"tool5", "capacity":100},
      {"subtask_id":"subtask11", "tool_id":"tool7", "capacity":5},
      {"subtask_id":"subtask11", "tool_id":"tool8", "capacity":20},
      {"subtask_id":"subtask13", "tool_id":"tool3", "capacity":300},
      {"subtask_id":"subtask13", "tool_id":"tool4", "capacity":200},
      {"subtask_id":"subtask13", "tool_id":"tool5", "capacity":500},
      {"subtask_id":"subtask13", "tool_id":"tool7", "capacity":30},
      {"subtask_id":"subtask13", "tool_id":"tool8", "capacity":300},
      {"subtask_id":"subtask15", "tool_id":"tool3", "capacity":500},
      {"subtask_id":"subtask15", "tool_id":"tool4", "capacity":300},
      {"subtask_id":"subtask15", "tool_id":"tool5", "capacity":500},
      {"subtask_id":"subtask15", "tool_id":"tool7", "capacity":30},
      {"subtask_id":"subtask15", "tool_id":"tool8", "capacity":200},
      {"subtask_id":"subtask17", "tool_id":"tool3", "capacity":500},
      {"subtask_id":"subtask17", "tool_id":"tool4", "capacity":200},
      {"subtask_id":"subtask17", "tool_id":"tool5", "capacity":500},
      {"subtask_id":"subtask17", "tool_id":"tool7", "capacity":30},
      {"subtask_id":"subtask17", "tool_id":"tool8", "capacity":200},
      {"subtask_id":"subtask19", "tool_id":"tool3", "capacity":500},
      {"subtask_id":"subtask19", "tool_id":"tool4", "capacity":200},
      {"subtask_id":"subtask19", "tool_id":"tool5", "capacity":500},
      {"subtask_id":"subtask19", "tool_id":"tool7", "capacity":30},
      {"subtask_id":"subtask19", "tool_id":"tool8", "capacity":200},
      {"subtask_id":"subtask21", "tool_id":"tool3", "capacity":500},
      {"subtask_id":"subtask21", "tool_id":"tool4", "capacity":200},
      {"subtask_id":"subtask21", "tool_id":"tool5", "capacity":500},
      {"subtask_id":"subtask21", "tool_id":"tool7", "capacity":30},
      {"subtask_id":"subtask21", "tool_id":"tool8", "capacity":200},
      {"subtask_id":"subtask23", "tool_id":"tool3", "capacity":500},
      {"subtask_id":"subtask23", "tool_id":"tool4", "capacity":200},
      {"subtask_id":"subtask23", "tool_id":"tool5", "capacity":500},
      {"subtask_id":"subtask23", "tool_id":"tool7", "capacity":30},
      {"subtask_id":"subtask23", "tool_id":"tool8", "capacity":200}
    ]
  }
}'::jsonb
);


-- =============================================================================
--  3. WORLD ENTITIES
-- =============================================================================

-- ── Стейкхолдеры ─────────────────────────────────────────────────────────────
INSERT INTO world_entities (id, entity_type, properties) VALUES
('st1', 'stakeholder', '{"name":"Фермер",      "description":"Меттью", "path_to_icon":null}'),
('st2', 'stakeholder', '{"name":"Сын фермера", "description":"Джон",   "path_to_icon":null}');

-- ── Инструменты ──────────────────────────────────────────────────────────────
INSERT INTO world_entities (id, entity_type, properties) VALUES
('tool1', 'tool', '{"name":"Лопата",  "description":"Штыковая лопата с усиленным черенком. Хорошо подходит для выкапывания картошки", "is_true":true,  "path_to_icon":null}'),
('tool2', 'tool', '{"name":"Нож",     "description":"Садовый нож с изогнутым лезвием. Поможет при сборе некоторых культур",          "is_true":true,  "path_to_icon":null}'),
('tool3', 'tool', '{"name":"Мешок",   "description":"Брезентовый мешок для сбора урожая с лямками через плечо",                      "is_true":true,  "path_to_icon":null}'),
('tool4', 'tool', '{"name":"Ведро",   "description":"Оцинкованное ведро на 10 литров, может вместить немного культур",               "is_true":true,  "path_to_icon":null}'),
('tool5', 'tool', '{"name":"Тачка",   "description":"Одноколесная садовая тачка. Перевозит все культуры во большом количестве",      "is_true":true,  "path_to_icon":null}'),
('tool6', 'tool', '{"name":"Серп",    "description":"Серп только повредит корневую систему овощей и поранит сборщика, подходит для сбора злаковых культур", "is_true":false, "path_to_icon":null}'),
('tool7', 'tool', '{"name":"Руки",    "description":"Всегда можно сделать все дела используя только руки",                           "is_true":true,  "path_to_icon":null}'),
('tool8', 'tool', '{"name":"Ящик",    "description":"Обычный деревянный ящик, вмещает немного культуры",                             "is_true":true,  "path_to_icon":null}');

-- ── Риски ─────────────────────────────────────────────────────────────────────
INSERT INTO world_entities (id, entity_type, properties) VALUES
('risk1', 'risk', '{"name":"Дождь",  "description":"Затяжной ливень. Размачивает землю до состояния жижи, затрудняет ходьбу и вызывает простуду", "location_id":["loc1"], "neutralizer_id":["neutralizer1"], "path_to_icon":null}'),
('risk2', 'risk', '{"name":"Гравий", "description":"Участок дороги к теплицам отсыпан крупным щебнем с острыми краями. Любая подошва скользит, нагрузка на суставы растёт, тележку заклинивает", "location_id":["loc2"], "neutralizer_id":["neutralizer2"], "path_to_icon":null}'),
('risk3', 'risk', '{"name":"Солнце", "description":"Полуденное солнце в безветренный день. Температура в теплице поднимается выше +45°C. Вызывает тепловой удар", "location_id":["loc3"], "neutralizer_id":["neutralizer3"], "path_to_icon":null}');

-- ── Нейтрализаторы ───────────────────────────────────────────────────────────
INSERT INTO world_entities (id, entity_type, properties) VALUES
('neutralizer1', 'neutralizer', '{"name":"Плащ",    "description":"Непромокаемый плащ из прорезиненной ткани с капюшоном, защищает от дождя",  "path_to_icon":null}'),
('neutralizer2', 'neutralizer', '{"name":"Ботинки", "description":"Высокие рабочие ботинки на подошве «ковш». Мелкие камни не застревают в протекторе, пятка зафиксирована. Можно уверенно ходить по гравию", "path_to_icon":null}'),
('neutralizer3', 'neutralizer', '{"name":"Шляпа",   "description":"Широкополая шляпа-сафари, под тульей — гелевый охлаждающий вкладыш. Спасает от палящего солнца", "path_to_icon":null}');

-- ── Локации (ферма) ───────────────────────────────────────────────────────────
INSERT INTO world_entities (id, entity_type, properties) VALUES
('loc1', 'location', '{"name":"Поле",    "action_area_id":["action_area1"], "path_to_icon":null}'),
('loc2', 'location', '{"name":"Огород",  "action_area_id":["action_area1"], "path_to_icon":null}'),
('loc3', 'location', '{"name":"Теплицы", "action_area_id":["action_area1"], "path_to_icon":null}');

-- ── Работники ─────────────────────────────────────────────────────────────────
INSERT INTO world_entities (id, entity_type, properties) VALUES
('worker1', 'worker', '{"name":"Игрок",        "effectiveness_coeff":1.0, "path_to_icon":null}'),
('worker2', 'worker', '{"name":"Сын фермера",  "effectiveness_coeff":0.8, "path_to_icon":null}');

-- ── Области действия (мини-карта) ────────────────────────────────────────────
INSERT INTO world_entities (id, entity_type, properties) VALUES
('action_area1', 'action_area', '{"name":"Ферма"}');

-- ── Области исследования (город) ─────────────────────────────────────────────
INSERT INTO world_entities (id, entity_type, properties) VALUES
('research_area1', 'research_area', '{"name":"Город"}');

-- ── Районы ───────────────────────────────────────────────────────────────────
INSERT INTO world_entities (id, entity_type, properties) VALUES
('district1', 'district', '{"research_area_id":["research_area1"], "name":"Богатый район",       "description":"Графские особняки с горящими магическими сферами вместо фонарей. Здесь живут алхимики-рантье, отставные инквизиторы и торговцы рудой."}'),
('district2', 'district', '{"research_area_id":["research_area1"], "name":"Зеленая роща",        "description":"Район друидов, лекарей и бродячих травников. Дома вросли в дубы. Вместо газет — доски объявлений с живыми листьями, которые шепчут новости."}'),
('district3', 'district', '{"research_area_id":["research_area1"], "name":"Полицейский район",   "description":"Казармы магического сыска, участки городской стражи и здание «Арканумского вестника правопорядка»."}'),
('district4', 'district', '{"research_area_id":["research_area1"], "name":"Портовый район",      "description":"Причал для магических барж и кораблей с зачарованными парусами."}'),
('district5', 'district', '{"research_area_id":["research_area1"], "name":"Район красных фонарей","description":"Мрачные переулки с красными магическими сферами. «Салоны иллюзий», где снимают проклятия одиночества за монету."}'),
('district6', 'district', '{"research_area_id":["research_area1"], "name":"Религиозный район",   "description":"Собор Трёх Лун, индульгенции с живой печатью и подпольные мастерские «честных календарей»."}'),
('district7', 'district', '{"research_area_id":["research_area1"], "name":"Торговый район",      "description":"Здесь же можно купить фальшивый выпуск любой газеты."}'),
('district8', 'district', '{"research_area_id":["research_area1"], "name":"Центральный район",   "description":"Здание Городского Календарного Совета, центральный район города."}');

-- ── Препятствия ───────────────────────────────────────────────────────────────
INSERT INTO world_entities (id, entity_type, properties) VALUES
('obstacle1', 'obstacle', '{"name":"Собаки", "description":"По дороге вы натолкнулись на диких собак и потратили время на то, чтобы убежать от них. Штраф 3 минуты.", "chance":1.0, "time_delay_in_day":3, "max_occurrence":5, "path_to_icon":null}'),
('obstacle2', 'obstacle', '{"name":"Забор",  "description":"На пути стоит забор. Вы потратили время, чтобы перелезть через него. Штраф 5 минут.",                    "chance":1.0, "time_delay_in_day":5, "max_occurrence":5, "path_to_icon":null}');

-- ── События ───────────────────────────────────────────────────────────────────
INSERT INTO world_entities (id, entity_type, properties) VALUES
('e1',  'event', '{"name":"Карета",          "description":"Одна наивная дворянка уверовала в гадание по звездам. Шанс 20% на каждом узле района на получения кареты — сокращает время перехода в 3 раза.", "district":["district1"], "research_area":["research_area1"], "event_type":"move_acceleration",       "time_delay_in_day":0,  "chance":0.2,  "max_occurrence":5}'),
('e2',  'event', '{"name":"Упавшие деревья", "description":"В районе был небольшой шторм и из-за этого упавшие деревья и обвалившиеся мосты перекрыли некоторые дороги. 3 дороги становятся недоступными.",  "district":["district2"], "research_area":["research_area1"], "event_type":"edge_break",              "time_delay_in_day":0,  "chance":1.0,  "max_occurrence":3}'),
('e3',  'event', '{"name":"Порядок",         "description":"Госслужащие сопровождают игрока по пути до следующего источника информации, освобождают от следующего негативного события. Шанс 5%.",             "district":["district3"], "research_area":["research_area1"], "event_type":"neutralize",              "time_delay_in_day":0,  "chance":0.05, "max_occurrence":1}'),
('e4',  'event', '{"name":"Запрягли",        "description":"Вас перепутали с грузчиком и заставили разгружать коробки в порту. Шанс 10% на каждом узле района.",                                              "district":["district2"], "research_area":["research_area1"], "event_type":"simple",                  "time_delay_in_day":10, "chance":0.1,  "max_occurrence":2}'),
('e5',  'event', '{"name":"Ящики",           "description":"Сегодня торговый конгломерат получил поставку, ящики преграждают улицы. 3 дороги становятся недоступны.",                                         "district":["district4"], "research_area":["research_area1"], "event_type":"edge_break",              "time_delay_in_day":0,  "chance":1.0,  "max_occurrence":3}'),
('e6',  'event', '{"name":"Перерыв на чай",  "description":"Проходя мимо заведения, вы увидели красавицу и зашли к ней на чашечку чая. Шанс 5% на каждом узле района.",                                       "district":["district5"], "research_area":["research_area1"], "event_type":"interaction_acceleration", "time_delay_in_day":20, "chance":0.05, "max_occurrence":2}'),
('e7',  'event', '{"name":"Бешеные собаки",  "description":"За последнюю неделю участились случаи нападения на прохожих собак. Шанс 5% на каждом узле района.",                                               "district":["district5"], "research_area":["research_area1"], "event_type":"simple",                  "time_delay_in_day":5,  "chance":0.05, "max_occurrence":5}'),
('e8',  'event', '{"name":"Благословение",   "description":"Проходя мимо церкви к вам обратился батенька и омыл святой водой. Шанс 15% на каждом узле района.",                                               "district":["district6"], "research_area":["research_area1"], "event_type":"neutralize",              "time_delay_in_day":10, "chance":0.15, "max_occurrence":2}'),
('e9',  'event', '{"name":"Бунт",            "description":"Еретики решили устранить религиозный район и есть шанс, что вас поймают и отвезут в другую точку. Шанс 5% на каждом узле района.",                "district":["district6"], "research_area":["research_area1"], "event_type":"teleportation",           "time_delay_in_day":0,  "chance":0.05, "max_occurrence":1}'),
('e10', 'event', '{"name":"Воришки",         "description":"В торговом районе началась ярмарка. Держите свои кошельки в безопасности: воришки на каждом шагу. Шанс 10%.",                                      "district":["district7"], "research_area":["research_area1"], "event_type":"simple",                  "time_delay_in_day":10, "chance":0.1,  "max_occurrence":3}'),
('e11', 'event', '{"name":"Старый друг",     "description":"Вы встретили старого друга-рикшу. Он отвезет вас до ближайшего источника информации. Шанс 3% на каждом узле карты.",                              "district":null,          "research_area":["research_area1"], "event_type":"teleportation",           "time_delay_in_day":10, "chance":0.03, "max_occurrence":1}'),
('e12', 'event', '{"name":"Караван",         "description":"В районе проходит торговый караван. 3 моста становятся недоступны.",                                                                                 "district":["district8"], "research_area":["research_area1"], "event_type":"edge_break",              "time_delay_in_day":0,  "chance":1.0,  "max_occurrence":3}');


-- =============================================================================
--  4. GAME SESSIONS  (пример начального состояния player1)
-- =============================================================================

INSERT INTO game_sessions (id, player_id, current_state) VALUES (
'a1b2c3d4-e5f6-7890-abcd-ef1234567890',
'player1',
'{
  "current_quest_id": "quest1",
  "status": "in_progress",
  "updated_at": "2024-01-15T10:30:00",
  "active_quests": [
    {
      "quest_template_id": "quest1",
      "started_at": "2024-01-15T10:30:00",
      "deadline":   "2024-01-20T10:30:00",
      "status": "in_progress",
      "progress": {
        "interview": {
          "selected_questions":  ["q1","q3","q4","q10"],
          "brief_fields_filled": ["field1","field3","field4"]
        },
        "navigator": {
          "visited_nodes":       ["n1","n2","n3"],
          "visited_sources":     ["is1","is3","is4"],
          "learned_tools":       ["tool1","tool2","tool3","tool6"],
          "learned_risks":       ["risk1","risk2"],
          "learned_neutralizers":["neutralizer1"]
        },
        "planner": {
          "tasks": [
            {"task_id":"task1", "completed":120, "target":120},
            {"task_id":"task2", "completed":0,   "target":120},
            {"task_id":"task3", "completed":30,  "target":70}
          ]
        }
      }
    }
  ],
  "completed_quests": ["quest0"],
  "inventory": [
    {"item_id":"tool1",        "type":"tool"},
    {"item_id":"tool2",        "type":"tool"},
    {"item_id":"tool3",        "type":"tool"},
    {"item_id":"neutralizer1", "type":"neutralizer"}
  ]
}'::jsonb
);


-- =============================================================================
--  5. GAME ANALYTICS  (пример статистики player1 / quest1)
-- =============================================================================

INSERT INTO game_analytics (session_id, metrics) VALUES (
'a1b2c3d4-e5f6-7890-abcd-ef1234567890',
'{
  "player_id":         "player1",
  "quest_template_id": "quest1",
  "completed_at":      "2024-01-15T10:30:00",
  "session_duration_total": 3600,

  "overall": {
    "total_time_seconds":               3600,
    "previous_quest_id":                "quest0",
    "time_since_previous_quest_hours":  24
  },

  "interview": {
    "time_seconds":                 300,
    "questions_asked":              7,
    "correct_answers_percentage":   66.7,
    "brief_fill_percentage":        66.8,
    "questions_detail": [
      {"question_id":"q1", "is_correct":true},
      {"question_id":"q2", "is_correct":true},
      {"question_id":"q3", "is_correct":true},
      {"question_id":"q4", "is_correct":false},
      {"question_id":"q5", "is_correct":true},
      {"question_id":"q7", "is_correct":true}
    ],
    "brief_fields_correct":   ["field1","field3","field4","field15"],
    "brief_fields_incorrect": ["field2","field14"],
    "brief_fields_missing":   ["field5","field6","field7","field8","field16"]
  },

  "navigator": {
    "time_remaining_seconds":         1800,
    "time_spent_seconds":             900,
    "total_sources_on_map":           6,
    "sources_visited":                3,
    "info_efficiency_percentage":     73.3,
    "unreliable_sources_skipped":     true,
    "sources_detail": [
      {"source_id":"is1", "type":"tools",       "value_level":"high",   "time_spent":90},
      {"source_id":"is3", "type":"tools",       "value_level":"medium", "time_spent":60},
      {"source_id":"is6", "type":"neutralizer", "value_level":"low",    "time_spent":10}
    ],
    "all_possible": {
      "tools":       ["tool1","tool2","tool3","tool4","tool5","tool6","tool7","tool8"],
      "risks":       ["risk1","risk2","risk3"],
      "neutralizers":["neutralizer1","neutralizer2","neutralizer3"]
    },
    "obtained": {
      "tools":       ["tool1","tool2","tool3","tool4","tool5","tool6"],
      "risks":       ["risk1","risk2"],
      "neutralizers":["neutralizer1"]
    },
    "obstacles": {
      "encountered": ["obstacle1"],
      "avoided":     ["obstacle2"],
      "saved_time_seconds": 5
    }
  },

  "planner": {
    "tasks_condition_met_percentage": 66.7,
    "tasks_completed_count":          2,
    "tasks_failed_count":             1,
    "total_target_units":             330,
    "total_collected_units":          285,
    "tasks_detail": [
      {
        "task_id":"task1", "culture_name":"Собрать картошку",
        "target_units":120, "collected_units":120, "completion_percentage":100,
        "completed":true, "day_limit":1, "completed_on_day":1, "condition_met":true,
        "assigned_worker":"worker1", "worker_coefficient":1.0,
        "selected_tool":"tool1", "tool_is_optimal":true, "tool_coefficient":1.0,
        "selected_gear":"neutralizer1", "risk_occurred":true, "risk_coefficient":1.0,
        "dice_roll":null,
        "final_productivity":30, "capacity_tool_used":false, "capacity_value":null,
        "unloading_time_seconds":0, "actual_time_seconds":14400,
        "optimal_time_seconds":14400, "time_efficiency_percentage":100
      },
      {
        "task_id":"task2", "culture_name":"Собрать тыквы",
        "target_units":120, "collected_units":90, "completion_percentage":75,
        "completed":true, "day_limit":4, "completed_on_day":0, "condition_met":false,
        "assigned_worker":"worker2", "worker_coefficient":0.8,
        "selected_tool":"tool2", "tool_is_optimal":true, "tool_coefficient":1.0,
        "selected_gear":"neutralizer1", "risk_occurred":true, "risk_coefficient":0.8,
        "dice_roll":null,
        "final_productivity":24, "capacity_tool_used":false, "capacity_value":null,
        "unloading_time_seconds":0, "actual_time_seconds":18000,
        "optimal_time_seconds":14400, "time_efficiency_percentage":80
      },
      {
        "task_id":"task3", "culture_name":"Собрать томаты",
        "target_units":70, "collected_units":20, "completion_percentage":28,
        "completed":false, "day_limit":4, "completed_on_day":0, "condition_met":false,
        "assigned_worker":"worker2", "worker_coefficient":0.8,
        "selected_tool":"tool7", "tool_is_optimal":false, "tool_coefficient":0.5,
        "selected_gear":"neutralizer2", "risk_occurred":true, "risk_coefficient":0.8,
        "dice_roll":1,
        "final_productivity":9.6, "capacity_tool_used":true, "capacity_value":20,
        "unloading_time_seconds":7200, "actual_time_seconds":28800,
        "optimal_time_seconds":8400, "time_efficiency_percentage":29.2
      }
    ],
    "tool_efficiency": [
      {"task_id":"task1", "subtask_id":"subtask1", "selected_tool":"tool1", "tool_is_optimal":true,  "optimal_tool_name":"tool1", "efficiency_loss_percentage":0},
      {"task_id":"task3", "subtask_id":"subtask7", "selected_tool":"tool7", "tool_is_optimal":false, "optimal_tool_name":"tool1", "efficiency_loss_percentage":50}
    ],
    "capacity_impact": [
      {
        "task_id":"task3", "subtask_id":"subtask7",
        "capacity_tool_name":"tool3", "capacity_value":20,
        "total_units":45, "trips_needed":3,
        "time_per_trip_seconds":1200, "total_unloading_time_seconds":3600
      }
    ],
    "risk_details": [
      {"task_id":"task2", "location_id":"loc1", "risk":"risk1", "was_risk_info_obtained":true,  "selected_gear":"neutralizer1", "gear_is_correct":true,  "dice_roll":null, "risk_occurred":false, "final_risk_coefficient":1.0},
      {"task_id":"task3", "location_id":"loc1", "risk":"risk1", "was_risk_info_obtained":true,  "selected_gear":"neutralizer2", "gear_is_correct":false, "dice_roll":2,    "risk_occurred":true,  "final_risk_coefficient":0.8}
    ]
  }
}'::jsonb
);
