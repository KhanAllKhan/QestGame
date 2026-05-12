package ru.rudny.dev.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.rudny.dev.model.QuestTemplate;
import ru.rudny.dev.model.WorldEntity;
import ru.rudny.dev.repository.QuestTemplateRepository;
import ru.rudny.dev.repository.WorldEntityRepository;

import java.util.List;

@RestController
@RequestMapping("/api/game")
@RequiredArgsConstructor
public class QuestController {

    private final QuestTemplateRepository questRepository;
    private final WorldEntityRepository worldRepository;

    // Получить описание квеста и всё интервью (JSON)
    @GetMapping("/quest/{id}")
    public QuestTemplate getQuest(@PathVariable String id) {
        return questRepository.findById(id).orElse(null);
    }

    // Получить список всех инструментов
    @GetMapping("/tools")
    public List<WorldEntity> getTools() {
        return worldRepository.findByEntityType("tool");
    }
}