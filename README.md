# TossPayments Payment API Server

Spring Boot 기반 토스페이먼츠 결제 API 서버입니다. 결제 요청을 처리하고 결제 이력을 데이터베이스에 저장하며, TossPayments MCP 서버와 연동할 수 있습니다.

## 🚀 주요 기능

- **결제 요청 처리**: 다양한 결제 수단 (카드, 간편결제 등) 지원
- **결제 이력 관리**: 결제 요청, 승인, 실패 등 모든 이력을 DB에 저장
- **TossPayments 연동**: 공식 API 또는 MCP 서버를 통한 결제 처리
- **RESTful API**: 완전한 REST API 제공
- **H2 콘솔**: 개발 및 테스트를 위한 H2 데이터베이스 콘솔

## 📋 시스템 요구사항

- Java 11+
- Gradle 8.5+
- Spring Boot 2.7.17

## 🏃 빠른 시작

### 1. 프로젝트 클론 및 실행

```bash
# 프로젝트 디렉토리에서
./gradlew bootRun
```

### 2. 서버 접근

- **API 서버**: http://localhost:8080
- **H2 콘솔**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:testdb`
  - Username: `sa`
  - Password: (빈 문자열)
- **Health Check**: http://localhost:8080/actuator/health

## 📚 API 문서

### 결제 관련 API

#### 1. 결제 요청
```http
POST /api/v1/payments
Content-Type: application/json

{
  "orderId": "order_20251127_001",
  "amount": 10000,
  "paymentMethod": "CARD",
  "cardCompany": "신한카드",
  "cardType": "신용카드",
  "customerName": "홍길동",
  "customerEmail": "test@example.com"
}
```

#### 2. 결제 승인
```http
POST /api/v1/payments/confirm
Content-Type: application/json

{
  "paymentKey": "pay_1234567890abcdef",
  "orderId": "order_20251127_001",
  "amount": 10000
}
```

#### 3. 결제 조회
```http
GET /api/v1/payments/order/{orderId}
GET /api/v1/payments/key/{paymentKey}
```

#### 4. 결제 목록 조회
```http
GET /api/v1/payments                     # 전체 목록 (페이징)
GET /api/v1/payments/status/{status}     # 상태별 조회
GET /api/v1/payments/method/{method}     # 결제수단별 조회
```

### 지원하는 결제 수단

- **CARD**: 일반 카드 결제
- **TOSSPAY**: 토스페이
- **KAKAOPAY**: 카카오페이
- **NAVERPAY**: 네이버페이
- **PAYCO**: 페이코
- **SAMSUNGPAY**: 삼성페이
- **VIRTUAL_ACCOUNT**: 가상계좌
- **MOBILE_PHONE**: 휴대폰 결제
- **ACCOUNT_TRANSFER**: 계좌이체

### 결제 상태

- **READY**: 준비
- **IN_PROGRESS**: 진행중
- **DONE**: 완료
- **CANCELED**: 취소
- **ABORTED**: 승인실패

## 🛠 개발 설정

### 환경 변수 설정

`src/main/resources/application.properties` 파일에서 다음 값들을 수정하세요:

```properties
# TossPayments 설정
toss.payments.secret-key=your_secret_key_here
toss.payments.client-key=your_client_key_here

# MCP 서버 설정 (선택사항)
mcp.server.url=http://localhost:8080
mcp.server.enabled=true
```

### 데이터베이스 설정

#### H2 (기본 설정 - 개발용)
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.h2.console.enabled=true
```

#### MySQL (프로덕션용)
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/toss_payment
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

## 🏗 프로젝트 구조

```
src/main/java/com/tosspayments/api/
├── TossPaymentApiApplication.java     # 메인 애플리케이션
├── config/
│   └── AppConfig.java                 # 설정 클래스
├── controller/
│   └── PaymentController.java         # REST API 컨트롤러
├── dto/
│   ├── PaymentRequest.java           # 결제 요청 DTO
│   ├── PaymentResponse.java          # 결제 응답 DTO
│   └── PaymentConfirmRequest.java    # 결제 승인 요청 DTO
├── entity/
│   └── PaymentHistory.java           # 결제 이력 엔티티
├── repository/
│   └── PaymentHistoryRepository.java # 데이터 접근 계층
└── service/
    └── PaymentService.java           # 비즈니스 로직
```

## 🧪 테스트

### 1. API 테스트
```bash
./gradlew test
```

### 2. 수동 테스트 (curl 예시)
```bash
# 결제 요청
curl -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "test_order_001",
    "amount": 10000,
    "paymentMethod": "CARD",
    "customerName": "테스트유저"
  }'

# 결제 조회
curl http://localhost:8080/api/v1/payments/order/test_order_001
```

## 🔧 빌드 및 배포

### 1. JAR 파일 생성
```bash
./gradlew build
```

### 2. Docker 이미지 생성 (선택사항)
```dockerfile
FROM openjdk:11-jre-slim
COPY build/libs/toss-payment-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]
```

## 📊 모니터링

Spring Boot Actuator를 통한 모니터링 엔드포인트:

- `/actuator/health` - 애플리케이션 상태
- `/actuator/info` - 애플리케이션 정보
- `/actuator/metrics` - 메트릭 정보

## 🤝 기여하기

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📝 라이선스

This project is licensed under the MIT License.

## 🙋‍♂️ 문의사항

프로젝트에 대한 문의사항이 있으시면 이슈를 생성해주세요.