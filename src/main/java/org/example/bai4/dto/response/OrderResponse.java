package org.example.bai4.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OrderResponse {

    private Long id;
    private Double totalAmount;
    private Double discountAmount;
    private Double finalAmount;
}
