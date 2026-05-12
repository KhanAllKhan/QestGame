package ru.rudny.dev.repository;

import ru.rudny.dev.model.WorldEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface WorldEntityRepository extends JpaRepository<WorldEntity, String> {
    // Все сущности одного типа: findByEntityType("tool"), findByEntityType("risk") ...
    List<WorldEntity> findByEntityType(String entityType);
}