package com.tosspayments.api.controller;

import com.tosspayments.api.dto.PaymentConfirmRequest;
import com.tosspayments.api.dto.PaymentRequest;
import com.tosspayments.api.dto.PaymentResponse;
import com.tosspayments.api.entity.PaymentHistory;
import com.tosspayments.api.service.PaymentService;
import com.tosspayments.api.repository.PaymentHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Validated
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentHistoryRepository paymentHistoryRepository;

    /**
     * 결제 요청
     */
    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest request) {
        log.info("결제 요청: orderId={}, amount={}, method={}", 
                request.getOrderId(), request.getAmount(), request.getPaymentMethod());
        
        PaymentResponse response = paymentService.processPayment(request);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 결제 승인
     */
    @PostMapping("/confirm")
    public ResponseEntity<PaymentResponse> confirmPayment(@Valid @RequestBody PaymentConfirmRequest request) {
        log.info("결제 승인 요청: paymentKey={}, orderId={}, amount={}", 
                request.getPaymentKey(), request.getOrderId(), request.getAmount());
        
        try {
            PaymentResponse response = paymentService.confirmPayment(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("결제 승인 실패", e);
            return ResponseEntity.badRequest().body(
                PaymentResponse.builder()
                    .success(false)
                    .errorMessage(e.getMessage())
                    .build()
            );
        }
    }

    /**
     * 주문 ID로 결제 내역 조회
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentHistory> getPaymentByOrderId(@PathVariable String orderId) {
        log.info("결제 내역 조회: orderId={}", orderId);
        
        Optional<PaymentHistory> payment = paymentHistoryRepository.findByOrderId(orderId);
        
        if (payment.isPresent()) {
            return ResponseEntity.ok(payment.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * paymentKey로 결제 내역 조회
     */
    @GetMapping("/key/{paymentKey}")
    public ResponseEntity<PaymentHistory> getPaymentByPaymentKey(@PathVariable String paymentKey) {
        log.info("결제 내역 조회: paymentKey={}", paymentKey);
        
        Optional<PaymentHistory> payment = paymentHistoryRepository.findByPaymentKey(paymentKey);
        
        if (payment.isPresent()) {
            return ResponseEntity.ok(payment.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 전체 결제 내역 조회 (페이징)
     */
    @GetMapping
    public ResponseEntity<Page<PaymentHistory>> getAllPayments(Pageable pageable) {
        log.info("전체 결제 내역 조회: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        
        Page<PaymentHistory> payments = paymentHistoryRepository.findAll(pageable);
        return ResponseEntity.ok(payments);
    }

    /**
     * 결제 상태별 조회
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<PaymentHistory>> getPaymentsByStatus(@PathVariable PaymentHistory.PaymentStatus status) {
        log.info("결제 상태별 조회: status={}", status);
        
        List<PaymentHistory> payments = paymentHistoryRepository.findByStatus(status);
        return ResponseEntity.ok(payments);
    }

    /**
     * 결제 수단별 조회
     */
    @GetMapping("/method/{method}")
    public ResponseEntity<List<PaymentHistory>> getPaymentsByMethod(@PathVariable PaymentHistory.PaymentMethod method) {
        log.info("결제 수단별 조회: method={}", method);
        
        List<PaymentHistory> payments = paymentHistoryRepository.findByPaymentMethod(method);
        return ResponseEntity.ok(payments);
    }

    /**
     * 카드사별 조회
     */
    @GetMapping("/card-company/{cardCompany}")
    public ResponseEntity<List<PaymentHistory>> getPaymentsByCardCompany(@PathVariable String cardCompany) {
        log.info("카드사별 조회: cardCompany={}", cardCompany);
        
        List<PaymentHistory> payments = paymentHistoryRepository.findByCardCompany(cardCompany);
        return ResponseEntity.ok(payments);
    }

    /**
     * 기간별 조회
     */
    @GetMapping("/date-range")
    public ResponseEntity<List<PaymentHistory>> getPaymentsByDateRange(
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate) {
        log.info("기간별 조회: startDate={}, endDate={}", startDate, endDate);
        
        List<PaymentHistory> payments = paymentHistoryRepository.findByDateRange(startDate, endDate);
        return ResponseEntity.ok(payments);
    }

    /**
     * 금액 범위별 조회
     */
    @GetMapping("/amount-range")
    public ResponseEntity<List<PaymentHistory>> getPaymentsByAmountRange(
            @RequestParam Integer minAmount,
            @RequestParam Integer maxAmount) {
        log.info("금액 범위별 조회: minAmount={}, maxAmount={}", minAmount, maxAmount);
        
        List<PaymentHistory> payments = paymentHistoryRepository.findByAmountRange(minAmount, maxAmount);
        return ResponseEntity.ok(payments);
    }

    /**
     * 헬스 체크
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("OK");
    }
}