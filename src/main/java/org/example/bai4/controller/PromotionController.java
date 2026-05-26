package org.example.bai4.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.bai4.dto.request.ApplyPromoRequest;
import org.example.bai4.dto.request.PromotionRequest;
import org.example.bai4.dto.response.OrderResponse;
import org.example.bai4.dto.response.PromotionResponse;
import org.example.bai4.service.PromotionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/promo")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;

    /**
     * POST /api/promo
     * Tạo mới một chương trình khuyến mãi.
     * @Valid kích hoạt Bean Validation trên PromotionRequest.
     */
    @PostMapping
    public ResponseEntity<PromotionResponse> createPromotion(
            @Valid @RequestBody PromotionRequest request) {

        log.debug("[POST /api/promo] Nhận yêu cầu tạo mã: code={}", request.getCode());
        PromotionResponse response = promotionService.createPromotion(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /api/promo/apply
     * Áp dụng mã giảm giá cho đơn hàng.
     * Bẫy: promoCode="EXPIRED" → 400, promoCode="CRASH" → 500.
     */
    @PostMapping("/apply")
    public ResponseEntity<OrderResponse> applyPromotion(
            @Valid @RequestBody ApplyPromoRequest request) {

        log.debug("[POST /api/promo/apply] orderId={}, promoCode={}",
                request.getOrderId(), request.getPromoCode());
        OrderResponse response = promotionService.applyPromotion(request);
        return ResponseEntity.ok(response);
    }
}
