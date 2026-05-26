package org.example.bai4.exception;

/**
 * Ngoại lệ nghiệp vụ tùy chỉnh.
 * Được ném ra khi dữ liệu đầu vào vi phạm quy tắc nghiệp vụ
 * (mã không tồn tại, mã hết hạn, v.v.).
 * Sẽ được bắt bởi GlobalExceptionHandler và trả về HTTP 400 + Log WARN.
 */
public class BusinessException extends RuntimeException {

    private final String errorCode;

    public BusinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
