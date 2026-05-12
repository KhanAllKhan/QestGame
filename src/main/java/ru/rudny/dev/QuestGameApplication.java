package ru.rudny.dev;

import ru.rudny.dev.model.QuestTemplate;
import ru.rudny.dev.model.WorldEntity;
import ru.rudny.dev.repository.QuestTemplateRepository;
import ru.rudny.dev.repository.WorldEntityRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class QuestGameApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuestGameApplication.class, args);
    }

    @Bean
    public CommandLineRunner demo(QuestTemplateRepository questRepo,
                                  WorldEntityRepository worldRepo) {
        return (args) -> {
            System.out.println("=== Проверка подключения к PostgreSQL ===");

            List<QuestTemplate> quests = questRepo.findAll();
            System.out.println("Квестов в базе: " + quests.size());
            quests.forEach(q -> System.out.println("  Quest: " + q.getId() + " — " + q.getName()));

            List<WorldEntity> tools = worldRepo.findByEntityType("tool");
            System.out.println("Инструментов в базе: " + tools.size());
            tools.forEach(t -> System.out.println("  Tool: " + t.getId()
                    + " — " + t.getProperties().get("name").asText()));

            System.out.println("=== Тест завершён ===");
        };
    }
}