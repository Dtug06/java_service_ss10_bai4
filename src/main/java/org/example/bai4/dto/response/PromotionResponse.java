package org.example.bai4.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PromotionResponse {

    private Long id;
    private String code;
    private Integer discountPercent;
    private Boolean isActive;
}
