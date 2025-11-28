package com.tosspayments.api.service;

import com.tosspayments.api.dto.PaymentConfirmRequest;
import com.tosspayments.api.dto.PaymentRequest;
import com.tosspayments.api.dto.PaymentResponse;
import com.tosspayments.api.entity.PaymentHistory;
import com.tosspayments.api.repository.PaymentHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentHistoryRepository paymentHistoryRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${toss.payments.base-url}")
    private String tossPaymentsBaseUrl;

    @Value("${toss.payments.secret-key}")
    private String secretKey;

    @Value("${mcp.server.url:}")
    private String mcpServerUrl;

    @Value("${mcp.server.enabled:false}")
    private boolean mcpServerEnabled;

    /**
     * 결제 요청 처리
     */
    public PaymentResponse processPayment(PaymentRequest request) {
        String requestId = UUID.randomUUID().toString();
        
        try {
            // 1. DB에 결제 요청 이력 저장 (READY 상태)
            PaymentHistory history = PaymentHistory.builder()
                    .requestId(requestId)
                    .orderId(request.getOrderId())
                    .paymentMethod(request.getPaymentMethod())
                    .cardCompany(request.getCardCompany())
                    .cardType(request.getCardType())
                    .amount(request.getAmount())
                    .status(PaymentHistory.PaymentStatus.READY)
                    .build();
            
            paymentHistoryRepository.save(history);
            log.info("결제 요청 저장 완료: orderId={}, requestId={}", request.getOrderId(), requestId);

            // 2. TossPayments API 호출 또는 MCP 서버 호출
            PaymentResponse response;
            if (mcpServerEnabled && mcpServerUrl != null && !mcpServerUrl.isEmpty()) {
                response = callMcpServer(request, requestId);
            } else {
                response = callTossPaymentsApi(request, requestId);
            }

            // 3. 결제 결과에 따라 DB 업데이트
            updatePaymentHistory(requestId, response);

            return response;
            
        } catch (Exception e) {
            log.error("결제 처리 중 오류 발생: orderId={}, error={}", request.getOrderId(), e.getMessage(), e);
            
            // 실패 이력 업데이트
            updatePaymentHistoryOnFailure(requestId, e.getMessage());
            
            return PaymentResponse.builder()
                    .orderId(request.getOrderId())
                    .success(false)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }

    /**
     * 결제 승인 처리
     */
    public PaymentResponse confirmPayment(PaymentConfirmRequest request) {
        try {
            // 1. TossPayments 결제 승인 API 호출
            String url = tossPaymentsBaseUrl + "/v1/payments/confirm";
            
            HttpHeaders headers = createTossPaymentsHeaders();
            
            Map<String, Object> body = new HashMap<>();
            body.put("paymentKey", request.getPaymentKey());
            body.put("orderId", request.getOrderId());
            body.put("amount", request.getAmount());
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            Map<String, Object> responseBody = response.getBody();
            
            log.info("TossPayments 결제 승인 응답: {}", responseBody);
            
            // 2. 응답 파싱 및 DB 업데이트
            PaymentResponse paymentResponse = parseConfirmResponse(responseBody);
            updatePaymentHistoryWithConfirmation(request.getOrderId(), paymentResponse, responseBody);
            
            return paymentResponse;
            
        } catch (HttpClientErrorException e) {
            log.error("TossPayments API 호출 실패: {}", e.getResponseBodyAsString());
            throw new RuntimeException("결제 승인 실패: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("결제 승인 처리 중 오류 발생", e);
            throw new RuntimeException("결제 승인 처리 중 오류 발생: " + e.getMessage());
        }
    }

    /**
     * MCP 서버 호출
     */
    private PaymentResponse callMcpServer(PaymentRequest request, String requestId) {
        try {
            String url = mcpServerUrl + "/payments/approve";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            Map<String, Object> body = new HashMap<>();
            body.put("orderId", request.getOrderId());
            body.put("amount", request.getAmount());
            body.put("paymentMethod", request.getPaymentMethod().name());
            body.put("requestId", requestId);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            Map<String, Object> responseBody = response.getBody();
            
            log.info("MCP 서버 응답: {}", responseBody);
            
            return parseMcpResponse(responseBody, request);
            
        } catch (Exception e) {
            log.error("MCP 서버 호출 실패", e);
            throw new RuntimeException("MCP 서버 연동 실패: " + e.getMessage());
        }
    }

    /**
     * TossPayments API 직접 호출
     */
    private PaymentResponse callTossPaymentsApi(PaymentRequest request, String requestId) {
        // 실제 TossPayments API 연동은 더 복잡한 과정이 필요
        // 여기서는 간단한 예시로 구현
        return PaymentResponse.builder()
                .orderId(request.getOrderId())
                .paymentMethod(request.getPaymentMethod())
                .amount(request.getAmount())
                .status(PaymentHistory.PaymentStatus.READY)
                .success(true)
                .build();
    }

    /**
     * TossPayments API 헤더 생성
     */
    private HttpHeaders createTossPaymentsHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        String auth = secretKey + ":";
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        headers.set("Authorization", "Basic " + encodedAuth);
        
        return headers;
    }

    /**
     * MCP 서버 응답 파싱
     */
    private PaymentResponse parseMcpResponse(Map<String, Object> responseBody, PaymentRequest request) {
        return PaymentResponse.builder()
                .paymentKey((String) responseBody.get("paymentKey"))
                .orderId(request.getOrderId())
                .paymentMethod(request.getPaymentMethod())
                .amount(request.getAmount())
                .status(PaymentHistory.PaymentStatus.DONE)
                .approvedAt(LocalDateTime.now())
                .success(true)
                .build();
    }

    /**
     * 결제 승인 응답 파싱
     */
    private PaymentResponse parseConfirmResponse(Map<String, Object> responseBody) {
        return PaymentResponse.builder()
                .paymentKey((String) responseBody.get("paymentKey"))
                .orderId((String) responseBody.get("orderId"))
                .amount((Integer) responseBody.get("totalAmount"))
                .status(PaymentHistory.PaymentStatus.DONE)
                .approvedAt(LocalDateTime.now())
                .approvalNumber((String) responseBody.get("approvalNumber"))
                .success(true)
                .build();
    }

    /**
     * 결제 이력 업데이트
     */
    private void updatePaymentHistory(String requestId, PaymentResponse response) {
        paymentHistoryRepository.findByOrderId(response.getOrderId())
                .ifPresent(history -> {
                    history.setPaymentKey(response.getPaymentKey());
                    history.setStatus(response.getStatus());
                    history.setApprovedAt(response.getApprovedAt());
                    history.setApprovalNumber(response.getApprovalNumber());
                    history.setResultCode(response.getResultCode());
                    history.setResultMessage(response.getResultMessage());
                    paymentHistoryRepository.save(history);
                });
    }

    /**
     * 결제 승인 이력 업데이트
     */
    private void updatePaymentHistoryWithConfirmation(String orderId, PaymentResponse response, Map<String, Object> tossResponse) {
        paymentHistoryRepository.findByOrderId(orderId)
                .ifPresent(history -> {
                    history.setPaymentKey(response.getPaymentKey());
                    history.setStatus(PaymentHistory.PaymentStatus.DONE);
                    history.setApprovedAt(LocalDateTime.now());
                    history.setApprovalNumber(response.getApprovalNumber());
                    
                    // TossPayments 응답에서 카드 정보 추출
                    if (tossResponse.get("card") != null) {
                        Map<String, Object> cardInfo = (Map<String, Object>) tossResponse.get("card");
                        history.setCardCompany((String) cardInfo.get("company"));
                        history.setCardType((String) cardInfo.get("cardType"));
                    }
                    
                    paymentHistoryRepository.save(history);
                });
    }

    /**
     * 실패 이력 업데이트
     */
    private void updatePaymentHistoryOnFailure(String requestId, String errorMessage) {
        // requestId로 찾기 (아직 paymentKey가 없을 수 있음)
        paymentHistoryRepository.findAll().stream()
                .filter(history -> requestId.equals(history.getRequestId()))
                .findFirst()
                .ifPresent(history -> {
                    history.setStatus(PaymentHistory.PaymentStatus.ABORTED);
                    history.setResultMessage(errorMessage);
                    paymentHistoryRepository.save(history);
                });
    }
}