package com.tosspayments.api.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import com.tosspayments.api.entity.PaymentHistory.PaymentStatus;
import com.tosspayments.api.entity.PaymentHistory.PaymentMethod;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse {

    private String paymentKey;
    private String orderId;
    private PaymentMethod paymentMethod;
    private String cardCompany;
    private String cardType;
    private Integer amount;
    private PaymentStatus status;
    private LocalDateTime approvedAt;
    private String approvalNumber;
    private String resultCode;
    private String resultMessage;
    private LocalDateTime createdAt;
    
    // 성공/실패 여부
    private boolean success;
    
    // 에러 메시지 (실패시)
    private String errorMessage;
}