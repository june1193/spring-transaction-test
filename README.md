## 스프링 트랜잭션 기초 데모 (Spring Boot + Gradle + H2)

간단한 결제 API와 결제 원장(로그) 저장을 통해 트랜잭션 유무에 따른 차이를 실습하는 프로젝트입니다.  
모든 소스에는 이해를 돕는 한글 주석을 포함했습니다.

### 기술 스택
- Spring Boot 3
- Spring Web
- Spring Data JPA
- H2 (in-memory)
- Gradle

### 실행 방법
로컬에 Gradle이 설치되어 있다고 가정합니다(gradle wrapper 포함 안 함).

```bash
gradle bootRun
```

서버가 8080 포트로 뜹니다.

### 주요 엔드포인트
- 트랜잭션 사용:
  - `POST /payments/tx`
- 트랜잭션 미사용(부분 커밋 가능성 확인):
  - `POST /payments/no-tx`
- 데이터 확인:
  - `GET /payments` (결제 목록)
  - `GET /payments/ledgers` (원장 목록)
- H2 콘솔: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:txdb`

### 요청 예시 (cURL)
성공(롤백 없음)
```bash
curl -X POST http://localhost:8080/payments/tx \
  -H "Content-Type: application/json" \
  -d '{ "amount": 10000, "userId": "userA", "failAfterPayment": false }'
```

실패(강제 예외, 전체 롤백 기대)
```bash
curl -X POST http://localhost:8080/payments/tx \
  -H "Content-Type: application/json" \
  -d '{ "amount": 10000, "userId": "userA", "failAfterPayment": true }'
```

트랜잭션 미사용(부분 커밋 가능)
```bash
curl -X POST http://localhost:8080/payments/no-tx \
  -H "Content-Type: application/json" \
  -d '{ "amount": 10000, "userId": "userB", "failAfterPayment": true }'
```

이 경우 결제(`Payment`)는 저장되지만, 강제 예외로 인해 원장(`PaymentLedger`)은 저장되지 않아
데이터 간 불일치(부분 커밋)를 확인할 수 있습니다.

### 코드 구조
- `com.example.tx.domain`
  - `Payment`, `PaymentLedger`: 결제와 결제 원장(로그) 엔터티
- `com.example.tx.repository`
  - `PaymentRepository`, `PaymentLedgerRepository`: JPA 저장소
- `com.example.tx.service`
  - `PaymentService`: 트랜잭션 O/X 두 가지 흐름 제공
- `com.example.tx.web`
  - `PaymentController`: REST API
  - `web.dto.PaymentRequest`: 요청 DTO

### 트랜잭션 핵심 포인트
- 서비스 계층의 `@Transactional`은 "메서드 전체"를 하나의 원자적인 단위로 만듭니다.
- 예외 발생 시 해당 범위 내에서 수행된 DB 작업은 모두 롤백됩니다.
- 서비스 메서드에 트랜잭션을 걸지 않으면, 저장소 호출 단위로 커밋되어 부분 커밋이 발생할 수 있습니다.


