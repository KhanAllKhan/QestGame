package ru.rudny.dev.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rudny.dev.controller.NavigatorController;
import ru.rudny.dev.dto.*;
import ru.rudny.dev.model.GameSession;
import ru.rudny.dev.model.QuestTemplate;
import ru.rudny.dev.model.WorldEntity;
import ru.rudny.dev.repository.GameSessionRepository;
import ru.rudny.dev.repository.QuestTemplateRepository;
import ru.rudny.dev.repository.WorldEntityRepository;

import java.util.*;
import java.util.stream.StreamSupport;

@Service
@RequiredArgsConstructor
public class NavigatorService {

    private final GameSessionRepository sessionRepo;
    private final QuestTemplateRepository questRepo;
    private final WorldEntityRepository worldRepo;
    private final QuestService questService;
    private final ObjectMapper objectMapper;

    /** Карта города */
    public MapDto getMap(UUID sessionId, String playerId) {
        GameSession session = questService.getOwnedSession(sessionId, playerId);
        JsonNode questContent = getQuestContent(session);
        JsonNode navContent = questContent.path("navigator");
        JsonNode navState = session.getCurrentState().path("navigator");

        List<String> visited = asStringList(navState.path("visited_nodes"));
        String currentNode = navState.path("current_node").asText(null);

        // Источники сгруппированные по узлам (из квеста)
        // В нашей схеме источники хранятся в навигаторе квеста
        // Привязка источника к узлу — через district → нужно расширить данные
        // Пока: источник is1 привязан к n1 и т.д. по порядку
        List<JsonNode> sources = new ArrayList<>();
        navContent.path("sources").forEach(sources::add);

        MapDto dto = new MapDto();
        dto.setCurrentNode(currentNode);
        dto.setVisitedNodes(visited);

        // Узлы
        List<MapDto.NodeDto> nodes = new ArrayList<>();
        int sourceIdx = 0;
        for (JsonNode n : navContent.path("nodes")) {
            MapDto.NodeDto nd = new MapDto.NodeDto();
            nd.setId(n.path("id").asText());
            nd.setDistrictId(n.path("district_id").get(0).asText());
            nd.setHasSource(sourceIdx < sources.size());
            sourceIdx++;
            nodes.add(nd);
        }
        dto.setNodes(nodes);

        // Рёбра
        List<MapDto.EdgeDto> edges = new ArrayList<>();
        for (JsonNode e : navContent.path("edges")) {
            MapDto.EdgeDto ed = new MapDto.EdgeDto();
            ed.setFrom(e.path("from").asText());
            ed.setTo(e.path("to").asText());
            ed.setType(e.path("type").asText());
            ed.setBlocked(false); // TODO: проверять активные события edge_break
            edges.add(ed);
        }
        dto.setEdges(edges);

        // Районы
        List<WorldEntity> districts = worldRepo.findByEntityType("district");
        dto.setDistricts(districts.stream().map(d -> {
            MapDto.DistrictDto dd = new MapDto.DistrictDto();
            dd.setId(d.getId());
            dd.setName(d.getProperties().path("name").asText());
            dd.setDescription(d.getProperties().path("description").asText());
            return dd;
        }).toList());

        return dto;
    }

    /** Переместиться в узел */
    @Transactional
    public MoveResultDto move(UUID sessionId, String toNode, String playerId) {
        GameSession session = questService.getOwnedSession(sessionId, playerId);
        JsonNode questContent = getQuestContent(session);

        // Проверяем что ребро существует
        String currentNode = session.getCurrentState()
                .path("navigator").path("current_node").asText(null);

        boolean edgeExists = StreamSupport.stream(
                        questContent.path("navigator").path("edges").spliterator(), false)
                .anyMatch(e ->
                        (e.path("from").asText().equals(currentNode) && e.path("to").asText().equals(toNode)) ||
                                (e.path("to").asText().equals(currentNode) && e.path("from").asText().equals(toNode)));

        // Первый ход — можно встать на любой узел
        if (currentNode != null && !edgeExists) {
            MoveResultDto fail = new MoveResultDto();
            fail.setSuccess(false);
            fail.setError("Нет дороги между " + currentNode + " и " + toNode);
            return fail;
        }

        // Бросаем кубик на событие
        MoveResultDto.EventDto event = rollEvent(session, toNode);

        // Обновляем состояние
        ObjectNode nav = (ObjectNode) session.getCurrentState().path("navigator");
        nav.put("current_node", toNode);
        ArrayNode visitedArr = (ArrayNode) nav.path("visited_nodes");
        if (asStringList(visitedArr).stream().noneMatch(toNode::equals)) {
            visitedArr.add(toNode);
        }
        sessionRepo.save(session);

        MoveResultDto dto = new MoveResultDto();
        dto.setSuccess(true);
        dto.setCurrentNode(toNode);
        dto.setTimeSpentMinutes(event != null ? event.getTimeDelay() : 0);
        dto.setEvent(event);
        return dto;
    }

    /** Источники в текущем узле */
    public NavigatorController.SourcesDto getSourcesAtCurrentNode(UUID sessionId, String playerId) {
        GameSession session = questService.getOwnedSession(sessionId, playerId);
        JsonNode questContent = getQuestContent(session);
        List<String> visited = asStringList(
                session.getCurrentState().path("navigator").path("visited_sources"));

        List<SourceDto> result = new ArrayList<>();
        for (JsonNode s : questContent.path("navigator").path("sources")) {
            SourceDto sd = new SourceDto();
            sd.setId(s.path("id").asText());
            sd.setName(s.path("name").asText());
            sd.setDescription(s.path("description").asText());
            sd.setType(s.path("type").asText());
            sd.setTimeMinutes(s.path("time").asInt());
            sd.setAlreadyVisited(visited.contains(s.path("id").asText()));
            result.add(sd);
        }

        NavigatorController.SourcesDto dto = new NavigatorController.SourcesDto();
        dto.setSources(result);
        return dto;
    }

    /** Посетить источник — получить инструменты/риски/нейтрализаторы */
    @Transactional
    public VisitResultDto visitSource(UUID sessionId, String sourceId, String playerId) {
        GameSession session = questService.getOwnedSession(sessionId, playerId);
        JsonNode questContent = getQuestContent(session);

        // Найти источник
        JsonNode source = StreamSupport.stream(
                        questContent.path("navigator").path("sources").spliterator(), false)
                .filter(s -> s.path("id").asText().equals(sourceId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Источник не найден: " + sourceId));

        List<String> visitedSources = asStringList(
                session.getCurrentState().path("navigator").path("visited_sources"));
        if (visitedSources.contains(sourceId)) {
            throw new IllegalStateException("Источник уже посещён");
        }

        // Достаём ресурсы из source
        List<String> resourceIds = asStringList(source.path("resources"));
        String type = source.path("type").asText();

        VisitResultDto.LearnedDto learned = new VisitResultDto.LearnedDto();
        learned.setTools(new ArrayList<>());
        learned.setRisks(new ArrayList<>());
        learned.setNeutralizers(new ArrayList<>());

        ObjectNode nav = (ObjectNode) session.getCurrentState().path("navigator");
        ArrayNode inventory = (ArrayNode) session.getCurrentState().path("inventory");

        for (String rid : resourceIds) {
            if ("none".equals(rid)) continue;
            worldRepo.findById(rid).ifPresent(entity -> {
                VisitResultDto.ItemDto item = new VisitResultDto.ItemDto();
                item.setId(entity.getId());
                item.setName(entity.getProperties().path("name").asText());
                item.setDescription(entity.getProperties().path("description").asText());

                switch (entity.getEntityType()) {
                    case "tool" -> {
                        item.setIsTrue(entity.getProperties().path("is_true").asBoolean());
                        learned.getTools().add(item);
                        ((ArrayNode) nav.path("learned_tools")).add(rid);
                        // Добавить в инвентарь
                        ObjectNode invItem = objectMapper.createObjectNode();
                        invItem.put("item_id", rid);
                        invItem.put("type", "tool");
                        inventory.add(invItem);
                    }
                    case "risk" -> {
                        learned.getRisks().add(item);
                        ((ArrayNode) nav.path("learned_risks")).add(rid);
                    }
                    case "neutralizer" -> {
                        learned.getNeutralizers().add(item);
                        ((ArrayNode) nav.path("learned_neutralizers")).add(rid);
                        ObjectNode invItem = objectMapper.createObjectNode();
                        invItem.put("item_id", rid);
                        invItem.put("type", "neutralizer");
                        inventory.add(invItem);
                    }
                }
            });
        }

        // Отмечаем источник как посещённый
        ((ArrayNode) nav.path("visited_sources")).add(sourceId);
        sessionRepo.save(session);

        VisitResultDto dto = new VisitResultDto();
        dto.setSourceId(sourceId);
        dto.setName(source.path("name").asText());
        dto.setDescription(source.path("description").asText());
        dto.setTimeSpentMinutes(source.path("time").asInt());
        dto.setLearned(learned);
        return dto;
    }

    /** Инвентарь игрока */
    public InventoryDto getInventory(UUID sessionId, String playerId) {
        GameSession session = questService.getOwnedSession(sessionId, playerId);

        List<VisitResultDto.ItemDto> tools = new ArrayList<>();
        List<VisitResultDto.ItemDto> neutralizers = new ArrayList<>();

        for (JsonNode inv : session.getCurrentState().path("inventory")) {
            String itemId = inv.path("item_id").asText();
            String itemType = inv.path("type").asText();
            worldRepo.findById(itemId).ifPresent(entity -> {
                VisitResultDto.ItemDto item = new VisitResultDto.ItemDto();
                item.setId(entity.getId());
                item.setName(entity.getProperties().path("name").asText());
                item.setDescription(entity.getProperties().path("description").asText());
                if ("tool".equals(itemType)) {
                    item.setIsTrue(entity.getProperties().path("is_true").asBoolean());
                    tools.add(item);
                } else {
                    neutralizers.add(item);
                }
            });
        }

        InventoryDto dto = new InventoryDto();
        dto.setTools(tools);
        dto.setNeutralizers(neutralizers);
        return dto;
    }

    // ── Вспомогательные ──────────────────────────────────────────────────────

    /** Бросок кубика на случайное событие при переходе в узел */
    private MoveResultDto.EventDto rollEvent(GameSession session, String nodeId) {
        List<WorldEntity> events = worldRepo.findByEntityType("event");
        Random rnd = new Random();

        for (WorldEntity e : events) {
            JsonNode props = e.getProperties();
            double chance = props.path("chance").asDouble(0);
            if (chance == 0 || chance == 1) continue; // газеты и зависимые — отдельная логика

            if (rnd.nextDouble() < chance) {
                MoveResultDto.EventDto dto = new MoveResultDto.EventDto();
                dto.setId(e.getId());
                dto.setName(props.path("name").asText());
                dto.setDescription(props.path("description").asText());
                dto.setEffect(props.path("event_type").asText());
                dto.setTimeDelay(props.path("time_delay_in_day").asInt());
                return dto;
            }
        }
        return null;
    }

    private JsonNode getQuestContent(GameSession session) {
        String questId = session.getCurrentState().path("current_quest_id").asText();
        return questRepo.findById(questId)
                .orElseThrow(() -> new IllegalStateException("Квест не найден"))
                .getContent();
    }

    private List<String> asStringList(JsonNode node) {
        return StreamSupport.stream(node.spliterator(), false)
                .map(JsonNode::asText).toList();
    }
}