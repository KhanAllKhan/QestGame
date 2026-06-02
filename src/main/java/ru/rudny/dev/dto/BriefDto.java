package ru.rudny.dev.dto;

import lombok.Data;

import java.util.List;

@Data
public class BriefDto {
    private List<BriefFieldDto> fields;

    @Data
    public static class BriefFieldDto {
        private String id;
        private String text;
        private String type;       // stakeholder | goal | location | workers
        private boolean confirmed;
        // is_true намеренно не отдаём клиенту — это скрытый флаг для проверки
    }
}
