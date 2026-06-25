package com.pockettrack.dto.response;

import com.pockettrack.model.Income;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncomeResponse {
    private Long          id;
    private BigDecimal    amount;
    private String        description;
    private String        category;
    private LocalDate     date;
    private Long          userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static IncomeResponse from(Income income) {
        return IncomeResponse.builder()
                .id(income.getId())
                .amount(income.getAmount())
                .description(income.getDescription())
                .category(income.getCategory())
                .date(income.getDate())
                .userId(income.getUser().getId())
                .createdAt(income.getCreatedAt())
                .updatedAt(income.getUpdatedAt())
                .build();
    }
}
