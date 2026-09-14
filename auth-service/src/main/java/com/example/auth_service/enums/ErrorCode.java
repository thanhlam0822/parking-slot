package com.example.auth_service.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION("Hệ thống xảy ra lỗi, vui lòng thử lại sau", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_CREDENTIALS("Email hoặc mật khẩu không chính xác", HttpStatus.UNAUTHORIZED),
    ACCOUNT_DISABLED("Tài khoản của bạn đã bị vô hiệu hóa", HttpStatus.FORBIDDEN),
    ACCOUNT_LOCKED("Tài khoản đã bị tạm khóa", HttpStatus.FORBIDDEN);

    private final String message;
    private final HttpStatus httpStatus;
}