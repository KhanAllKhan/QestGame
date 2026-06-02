package ru.rudny.dev.dto;


import lombok.Data;

import java.util.List;


@Data
public class QuestDto {
    private String id;
    private String name;
    private String description;
    private List<StakeholderDto> stakeholders;

    @Data
    public static class StakeholderDto {
        private String id;
        private String name;
        private String description;
    }
}