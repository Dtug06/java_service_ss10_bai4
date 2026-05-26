package org.example.bai4.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.bai4.dto.request.ApplyPromoRequest;
import org.example.bai4.dto.request.PromotionRequest;
import org.example.bai4.dto.response.OrderResponse;
import org.example.bai4.dto.response.PromotionResponse;
import org.example.bai4.entity.Order;
import org.example.bai4.entity.Promotion;
import org.example.bai4.exception.BusinessException;
import org.example.bai4.repository.OrderRepository;
import org.example.bai4.repository.PromotionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionService {

    private final PromotionRepository promotionRepository;
    private final OrderRepository orderRepository;

    // ----------------------------------------------------------------
    // Tạo mới chương trình khuyến mãi
    // ----------------------------------------------------------------
    @Transactional
    public PromotionResponse createPromotion(PromotionRequest request) {
        log.debug("[createPromotion] Bắt đầu tạo mã khuyến mãi: code={}, discountPercent={}",
                request.getCode(), request.getDiscountPercent());

        Promotion promotion = Promotion.builder()
                .code(request.getCode())
                .discountPercent(request.getDiscountPercent())
                .isActive(request.getIsActive())
                .build();

        Promotion saved = promotionRepository.save(promotion);
        log.debug("[createPromotion] Tạo thành công: id={}", saved.getId());

        return PromotionResponse.builder()
                .id(saved.getId())
                .code(saved.getCode())
                .discountPercent(saved.getDiscountPercent())
                .isActive(saved.getIsActive())
                .build();
    }

    // ----------------------------------------------------------------
    // Áp dụng mã giảm giá cho đơn hàng
    // Bẫy dữ liệu:
    //   - promoCode = "EXPIRED" → ném BusinessException (HTTP 400, Log WARN)
    //   - promoCode = "CRASH"   → ném NullPointerException (HTTP 500, Log ERROR)
    // ----------------------------------------------------------------
    @Transactional
    public OrderResponse applyPromotion(ApplyPromoRequest request) {
        log.debug("[applyPromotion] orderId={}, promoCode={}", request.getOrderId(), request.getPromoCode());

        // --- Bẫy dữ liệu 1: CRASH → giả lập lỗi hệ thống ---
        if ("CRASH".equalsIgnoreCase(request.getPromoCode())) {
            log.debug("[applyPromotion] Phát hiện promoCode=CRASH, chuẩn bị ném NullPointerException");
            // Chủ động ném NPE để kiểm tra Global Exception Handler bắt HTTP 500
            String nullRef = null;
            nullRef.length(); // NullPointerException
        }

        // --- Bẫy dữ liệu 2: EXPIRED → giả lập mã hết hạn ---
        if ("EXPIRED".equalsIgnoreCase(request.getPromoCode())) {
            log.warn("[applyPromotion] Mã khuyến mãi đã hết hạn: promoCode={}", request.getPromoCode());
            throw new BusinessException("PROMO_INVALID", "Mã khuyến mãi '" + request.getPromoCode() + "' đã hết hạn hoặc bị vô hiệu hóa");
        }

        // --- Kiểm tra mã tồn tại trong DB ---
        Promotion promotion = promotionRepository.findByCode(request.getPromoCode())
                .orElseThrow(() -> {
                    log.warn("[applyPromotion] Mã khuyến mãi không tồn tại: promoCode={}", request.getPromoCode());
                    return new BusinessException("PROMO_INVALID",
                            "Mã khuyến mãi '" + request.getPromoCode() + "' không tồn tại");
                });

        // --- Kiểm tra trạng thái kích hoạt ---
        if (!Boolean.TRUE.equals(promotion.getIsActive())) {
            log.warn("[applyPromotion] Mã khuyến mãi không còn hoạt động: promoCode={}", request.getPromoCode());
            throw new BusinessException("PROMO_INVALID",
                    "Mã khuyến mãi '" + request.getPromoCode() + "' hiện không còn hoạt động");
        }

        // --- Kiểm tra đơn hàng tồn tại ---
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> {
                    log.warn("[applyPromotion] Đơn hàng không tồn tại: orderId={}", request.getOrderId());
                    return new BusinessException("ORDER_NOT_FOUND",
                            "Đơn hàng với ID " + request.getOrderId() + " không tồn tại");
                });

        // --- Tính toán giảm giá và cập nhật đơn hàng ---
        double discountAmount = order.getTotalAmount() * promotion.getDiscountPercent() / 100.0;
        double finalAmount = order.getTotalAmount() - discountAmount;

        order.setDiscountAmount(discountAmount);
        order.setFinalAmount(finalAmount);
        Order updated = orderRepository.save(order);

        log.debug("[applyPromotion] Áp dụng thành công: orderId={}, discountPercent={}%, discountAmount={}, finalAmount={}",
                updated.getId(), promotion.getDiscountPercent(), discountAmount, finalAmount);

        return OrderResponse.builder()
                .id(updated.getId())
                .totalAmount(updated.getTotalAmount())
                .discountAmount(updated.getDiscountAmount())
                .finalAmount(updated.getFinalAmount())
                .build();
    }
}
