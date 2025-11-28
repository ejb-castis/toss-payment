package com.tosspayments.api.entity;

import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "payment_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id", nullable = false, length = 64)
    private String requestId;

    @Column(name = "payment_key", length = 64)
    private String paymentKey;

    @Column(name = "order_id", nullable = false, length = 64)
    private String orderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 32)
    private PaymentMethod paymentMethod;

    @Column(name = "card_company", length = 32)
    private String cardCompany;

    @Column(name = "card_type", length = 32)
    private String cardType;

    @Column(name = "amount", nullable = false)
    private Integer amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private PaymentStatus status;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "approval_number", length = 64)
    private String approvalNumber;

    @Column(name = "result_code", length = 16)
    private String resultCode;

    @Column(name = "result_message", length = 255)
    private String resultMessage;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // 결제 수단 enum
    public enum PaymentMethod {
        CARD("카드"),
        TOSSPAY("토스페이"),
        KAKAOPAY("카카오페이"),
        NAVERPAY("네이버페이"),
        PAYCO("페이코"),
        SAMSUNGPAY("삼성페이"),
        VIRTUAL_ACCOUNT("가상계좌"),
        MOBILE_PHONE("휴대폰"),
        ACCOUNT_TRANSFER("계좌이체"),
        GIFT_CERTIFICATE("상품권");

        private final String displayName;

        PaymentMethod(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // 결제 상태 enum
    public enum PaymentStatus {
        READY("준비"),
        IN_PROGRESS("진행중"),
        WAITING_FOR_DEPOSIT("입금대기"),
        DONE("완료"),
        CANCELED("취소"),
        PARTIAL_CANCELED("부분취소"),
        ABORTED("승인실패"),
        EXPIRED("만료");

        private final String displayName;

        PaymentStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}