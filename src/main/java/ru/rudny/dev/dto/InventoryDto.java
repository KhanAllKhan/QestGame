package ru.rudny.dev.dto;

import lombok.Data;

import java.util.List;

@Data
public class InventoryDto {
    private List<VisitResultDto.ItemDto> tools;
    private List<VisitResultDto.ItemDto> neutralizers;
}
