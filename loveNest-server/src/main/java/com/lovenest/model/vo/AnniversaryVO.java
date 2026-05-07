package com.lovenest.model.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class AnniversaryVO {
    private Long id;
    private String title;
    private String type;
    private String typeLabel;
    private LocalDate date;
    private String description;
    private Long daysUntil;
    private Long daysSince;
    private Boolean isToday;
}
