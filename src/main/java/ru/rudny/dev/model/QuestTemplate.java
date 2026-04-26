package ru.rudny.dev.model;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Table(name = "quest_templates")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuestTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "quest_name", nullable = false)
    private String questName;

    @Column(name = "giver_id")
    private UUID giverId;


    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "quest_logic", columnDefinition = "jsonb")
    private JsonNode questLogic;
}