package ru.rudny.dev;

import ru.rudny.dev.model.QuestTemplate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import ru.rudny.dev.repository.QuestTemplateRepository;

import java.util.List;

@SpringBootApplication
public class QuestGameApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuestGameApplication.class, args);
    }

    @Bean
    public CommandLineRunner demo(QuestTemplateRepository repository) {
        return (args) -> {
            System.out.println("Проверка подключения к Docker Postgres");

            try {
                List<QuestTemplate> quests = repository.findAll();
                if (quests.isEmpty()) {
                    System.out.println("Подключено успешно, но в таблице пока нет записей.");
                } else {
                    quests.forEach(q -> System.out.println("Нашел квест: " + q.getQuestName()));
                }
            } catch (Exception e) {
                System.err.println("Ошибка при чтении из базы: " + e.getMessage());
            }

            System.out.println("Тест завершен");
        };
    }
}