package com.tosspayments.api.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import com.tosspayments.api.entity.PaymentHistory.PaymentMethod;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequest {

    @NotBlank(message = "주문 ID는 필수입니다")
    private String orderId;

    @NotNull(message = "결제 금액은 필수입니다")
    @Positive(message = "결제 금액은 0보다 커야 합니다")
    private Integer amount;

    @NotNull(message = "결제 수단은 필수입니다")
    private PaymentMethod paymentMethod;

    private String cardCompany;
    private String cardType;
    
    @NotBlank(message = "고객 이름은 필수입니다")
    private String customerName;
    
    private String customerEmail;
    private String customerPhone;
    private String successUrl;
    private String failUrl;
}