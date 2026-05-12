package ru.rudny.dev.model;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;


@Entity
@Table(name = "world_entities")
@Data
public class WorldEntity {

    @Id
    private String id;

    @Column(name = "entity_type", nullable = false)
    private String entityType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private JsonNode properties;
}