package ru.rudny.dev.repository;

import ru.rudny.dev.model.QuestTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QuestTemplateRepository extends JpaRepository<QuestTemplate, String> {
    // Пример: найти квест по части имени
    List<QuestTemplate> findByNameContainingIgnoreCase(String name);
}