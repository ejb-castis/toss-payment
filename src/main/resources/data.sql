-- 샘플 데이터 삽입 (테스트용)
INSERT INTO payment_history (
    request_id, payment_key, order_id, payment_method, card_company, card_type, 
    amount, status, approved_at, approval_number, result_code, result_message
) VALUES 
    ('req_001', 'pay_001', 'order_001', 'CARD', '신한카드', '신용카드', 10000, 'DONE', CURRENT_TIMESTAMP, 'APPR_001', '0000', '정상 승인'),
    ('req_002', 'pay_002', 'order_002', 'TOSSPAY', '토스페이', NULL, 25000, 'DONE', CURRENT_TIMESTAMP, 'APPR_002', '0000', '정상 승인'),
    ('req_003', 'pay_003', 'order_003', 'KAKAOPAY', '카카오페이', NULL, 15000, 'DONE', CURRENT_TIMESTAMP, 'APPR_003', '0000', '정상 승인'),
    ('req_004', 'pay_004', 'order_004', 'CARD', '국민카드', '체크카드', 30000, 'CANCELED', CURRENT_TIMESTAMP, 'APPR_004', '0001', '사용자 취소'),
    ('req_005', NULL, 'order_005', 'CARD', '삼성카드', '신용카드', 50000, 'ABORTED', NULL, NULL, '9999', '결제 실패');