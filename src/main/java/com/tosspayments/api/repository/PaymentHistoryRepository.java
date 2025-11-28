package com.tosspayments.api.repository;

import com.tosspayments.api.entity.PaymentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentHistoryRepository extends JpaRepository<PaymentHistory, Long> {

    // 주문 ID로 결제 내역 조회
    Optional<PaymentHistory> findByOrderId(String orderId);

    // paymentKey로 결제 내역 조회
    Optional<PaymentHistory> findByPaymentKey(String paymentKey);

    // 결제 상태별 조회
    List<PaymentHistory> findByStatus(PaymentHistory.PaymentStatus status);

    // 결제 수단별 조회
    List<PaymentHistory> findByPaymentMethod(PaymentHistory.PaymentMethod paymentMethod);

    // 특정 기간 내 결제 내역 조회
    @Query("SELECT p FROM PaymentHistory p WHERE p.createdAt BETWEEN :startDate AND :endDate")
    List<PaymentHistory> findByDateRange(@Param("startDate") LocalDateTime startDate, 
                                       @Param("endDate") LocalDateTime endDate);

    // 카드사별 결제 내역 조회
    List<PaymentHistory> findByCardCompany(String cardCompany);

    // 금액 범위별 결제 내역 조회
    @Query("SELECT p FROM PaymentHistory p WHERE p.amount BETWEEN :minAmount AND :maxAmount")
    List<PaymentHistory> findByAmountRange(@Param("minAmount") Integer minAmount, 
                                         @Param("maxAmount") Integer maxAmount);
}