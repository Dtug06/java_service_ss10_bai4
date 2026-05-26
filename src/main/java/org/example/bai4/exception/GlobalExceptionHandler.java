package org.example.bai4.exception;

import lombok.extern.slf4j.Slf4j;
import org.example.bai4.dto.response.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * Tầng xử lý ngoại lệ tập trung cho toàn bộ ứng dụng.
 *
 * Phân cấp xử lý:
 *  - BusinessException        → HTTP 400 + Log WARN  (lỗi nghiệp vụ do người dùng)
 *  - MethodArgumentNotValid   → HTTP 400 + Log WARN  (vi phạm @Validation)
 *  - Exception (catch-all)    → HTTP 500 + Log ERROR (lỗi hệ thống không xác định)
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ----------------------------------------------------------------
    // 1. Lỗi nghiệp vụ: mã không tồn tại, mã hết hạn, v.v.
    // ----------------------------------------------------------------
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex) {
        log.warn("[BUSINESS ERROR] errorCode={} | message={}", ex.getErrorCode(), ex.getMessage());

        ErrorResponse body = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // ----------------------------------------------------------------
    // 2. Lỗi validation đầu vào (@Valid trên Request Body)
    // ----------------------------------------------------------------
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        // Gom tất cả lỗi field thành một chuỗi thông báo
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));

        log.warn("[VALIDATION ERROR] {}", details);

        ErrorResponse body = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .errorCode("PROMO_INVALID")
                .message(details)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // ----------------------------------------------------------------
    // 3. Lỗi hệ thống: NullPointerException, lỗi hạ tầng, v.v.
    //    Ẩn hoàn toàn Stack Trace với Client, chỉ ghi log nội bộ.
    // ----------------------------------------------------------------
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        // Ghi đầy đủ Stack Trace vào log nội bộ để debug
        log.error("[SYSTEM ERROR] Unexpected exception: {}", ex.getMessage(), ex);

        ErrorResponse body = ErrorResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Lỗi máy chủ nội bộ. Vui lòng liên hệ quản trị viên")
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
