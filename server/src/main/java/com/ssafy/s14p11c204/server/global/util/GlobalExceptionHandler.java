package com.ssafy.s14p11c204.server.global.util;

import jakarta.validation.ConstraintViolation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice class GlobalExceptionHandler {
    /**
     * 예외 :  @PathVariable  및 @RequestParam 검증 실패 시 발생 (예: @Positive)
     */
    @ExceptionHandler(jakarta.validation.ConstraintViolationException.class)
    public org.springframework.http.ResponseEntity<String> handleConstraintViolation(jakarta.validation.ConstraintViolationException e) {
        // 예외 메시지에서 "sendRequest.targetUserId: " 같은 메서드명 부분 떼고 깔끔하게 메시지만 추출
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .findFirst()
                .orElse(e.getMessage());

        return org.springframework.http.ResponseEntity
                .status(org.springframework.http.HttpStatus.BAD_REQUEST) // 400 Error
                .body(message);
    }
}
