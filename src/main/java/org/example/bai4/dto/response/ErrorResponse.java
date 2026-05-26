package org.example.bai4.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

/**
 * Cấu trúc JSON phản hồi lỗi đồng nhất cho toàn hệ thống.
 * errorCode chỉ xuất hiện khi có giá trị (lỗi nghiệp vụ 400).
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private int status;

    private String errorCode;

    private String message;
}
