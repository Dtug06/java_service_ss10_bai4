package org.example.bai4.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplyPromoRequest {

    @NotNull(message = "ID đơn hàng không được để trống")
    private Long orderId;

    @NotBlank(message = "Mã khuyến mãi không được để trống")
    private String promoCode;
}
