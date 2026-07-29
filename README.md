# msa-toy — 카드 결제 흐름 MSA 토이 프로젝트

VAN(거래수신) → PAYMENT(승인/취소) → CLR(정산·알림) 3개 서비스로 카드 결제 한 건이 흐르는 과정을
**동기 REST 호출**과 **비동기 메시징**으로 나눠 구현한 학습용 프로젝트입니다.

---

## 1. 프로젝트 개요

### 1.1 목표

실제 카드사 시스템의 축소판을 직접 만들어보며 다음을 체득하는 것이 목적입니다.

- 서비스 경계를 나누고 서비스 간 통신 방식(REST vs MQ)을 **상황에 맞게 선택**하기
- 돈이 오가는 로직에서 **동시성·멱등성**을 어떻게 막는지 경험하기
- 분산 환경에서 **하나의 요청을 로그로 추적**하는 방법(correlationId) 익히기
- 회사 표준 스택(Spring Boot 2.1 + Undertow + Oracle + 사내 commonlibs) 위에서 개발/배포 구조 이해하기

### 1.2 서비스 구성

| 서비스 | 포트 | 역할 | DB 스키마 | 사용 미들웨어 |
|---|---|---|---|---|
| `van-service` | 8081 | 거래 수신(주문 생성/취소/조회). 결제는 PAYMENT에 위임 | `VAN_OWNER` | — (REST Client) |
| `payment-service` | 8082 | 카드 잔액 검증 → 승인/거절/취소 처리 | `PAY_OWNER` | Redis, RabbitMQ(Producer) |
| `clr-service` | 8083 | 승인 이벤트 수신 → 알림/정산 처리 | `CLR_OWNER` | RabbitMQ(Consumer) |

> **핵심 설계 원칙: DB per Service**
> 세 서비스는 같은 Oracle 인스턴스(`XEPDB1`)를 쓰지만 **스키마(계정)를 완전히 분리**했습니다.
> VAN은 `PAY_PAYMENT` 테이블을 직접 조회할 수 없고, 반드시 PAYMENT의 API를 통해서만 결제 정보를 얻습니다.
> 서로의 데이터를 참조하는 유일한 연결고리는 `TRAN_ID` / `PAYMENT_ID` 라는 **논리적 ID**뿐입니다.

### 1.3 아키텍처

```
                        ┌──────────────────────────────┐
                        │   Client (Swagger / curl)    │
                        └───────────────┬──────────────┘
                                        │ POST /api/van/order
                                        ▼
        ┌───────────────────────────────────────────────────┐
        │  van-service : 8081        (VAN_OWNER)            │
        │  · 거래 생성/상태관리  · 승인번호 발급              │
        │  · @Valid 요청검증    · 페이징 조회                │
        └──────────────┬────────────────────────────────────┘
                       │ ① 동기 REST (RestTemplate)
                       │    POST /api/payments
                       ▼
        ┌───────────────────────────────────────────────────┐    ┌──────────┐
        │  payment-service : 8082    (PAY_OWNER)            │◄──►│  Redis   │
        │  · 멱등키 선점  · 비관적 락(FOR UPDATE)            │    │  (멱등키) │
        │  · 잔액 차감    · 응답코드(00/51/62) 결정          │    └──────────┘
        └──────────────┬────────────────────────────────────┘
                       │ ② 비동기 이벤트 (@Async + AMQP)
                       ▼
              ┌─────────────────────────────┐
              │        RabbitMQ             │
              │  payment.direct.ex          │
              │    └─ approved.queue ──┐    │
              │  dlExchange            │    │
              │    └─ dlQueue          │    │
              └────────────────────────┼────┘
                                       ▼
        ┌───────────────────────────────────────────────────┐
        │  clr-service : 8083        (CLR_OWNER)            │
        │  · @RabbitListener  · 알림/정산 적재               │
        └───────────────────────────────────────────────────┘
```

### 1.4 통신 방식을 나눈 기준

| 구간 | 방식 | 이유 |
|---|---|---|
| VAN → PAYMENT | **동기 REST** | 승인 결과를 **즉시 알아야** 주문 상태(PAID/PAY_FAILED)를 확정할 수 있음. 사용자 응답에 직결 |
| PAYMENT → CLR | **비동기 MQ** | 알림·정산은 **늦어도 되는 후처리**. CLR이 죽어도 결제는 성공해야 하므로 결합도를 끊음 |

### 1.5 상태 전이

**VAN (`VanStatus`)**
```
CREATED ──(승인 성공)──► PAID ──(취소 성공)──► CANCELED
   │
   └──(거절/통신실패)──► PAY_FAILED
```

**PAYMENT (`PaymentStatus`)**
```
APPROVED ──(취소)──► CANCELED
DECLINED  (잔액부족 51 / 제한카드 62)
FAILED
```

### 1.6 실행 방법

**전제 인프라 (로컬 Docker)**

| 미들웨어 | 접속 정보 |
|---|---|
| Oracle XE | `localhost:1521/XEPDB1` |
| Redis | `localhost:6379` |
| RabbitMQ | `localhost:5672` (guest/guest) |

**DDL 적용** — JPA 자동 생성(`ddl-auto=none`)을 쓰지 않으므로 반드시 수동 실행합니다.

```bash
# 각 스키마 계정으로 접속해 실행
sqlplus VAN_OWNER/van123@localhost:1521/XEPDB1  @van-service/toy-van.sql
sqlplus PAY_OWNER/pay123@localhost:1521/XEPDB1  @payment-service/toy-pay.sql
sqlplus CLR_OWNER/clr123@localhost:1521/XEPDB1  @clr-service/toy-clr.sql
```

**기동** — 각 서비스는 독립 Gradle 프로젝트입니다(루트 멀티모듈 아님).

```bash
cd van-service     && ./gradlew bootRun    # 8081
cd payment-service && ./gradlew bootRun    # 8082
cd clr-service     && ./gradlew bootRun    # 8083
```

**배포 시 외부 설정 분리** — 같은 jar를 개발/dev3/운영에 올리고 `cfg/`만 교체합니다.

```bash
java -jar van-service.jar \
  -Dspring.config.location=classpath:/,file:cfg/ \
  -Dlogging.config=cfg/logback.xml
```

**확인용 엔드포인트**

| URL | 설명 |
|---|---|
| `http://localhost:808X/swagger-ui.html` | Swagger UI |
| `http://localhost:808X/health` | Actuator health (`base-path=/`) |
| `http://localhost:808X/ping` | 단순 생존 확인 |

---

## 2. 시퀀스 다이어그램

### 2.1 정상 승인 (Happy Path)

```mermaid
sequenceDiagram
    autonumber
    actor C as Client
    participant V as van-service:8081
    participant VDB as VAN_OWNER
    participant P as payment-service:8082
    participant R as Redis
    participant PDB as PAY_OWNER
    participant MQ as RabbitMQ
    participant CL as clr-service:8083

    C->>V: POST /api/van/order<br/>{userId, productName, amount}
    Note over V: CorrelationFilter가 correlationId 발급<br/>이후 모든 로그에 T[correlationId] 자동 기록
    V->>V: @Valid 요청 검증
    V->>VDB: INSERT VAN_TRANSACTION (STATUS=CREATED)

    V->>P: POST /api/payments<br/>{tranId, cardId, amount}
    Note over P: @Transactional 시작

    P->>R: SETNX pay:tran:{tranId} (TTL 10m)
    R-->>P: true (최초 요청)

    P->>PDB: SELECT ... FOR UPDATE (PAY_CARD)
    Note over PDB: 비관적 락 — 같은 카드 동시요청 직렬화

    P->>P: 카드 상태 ACTIVE? 잔액 >= amount?
    P->>PDB: UPDATE PAY_CARD SET BALANCE = BALANCE - amount
    P->>PDB: INSERT PAY_PAYMENT (APPROVED, rspCd=00)

    P->>MQ: publish payment.approved (@Async, notify-pool)
    Note over P: @Transactional 커밋

    P-->>V: 200 {code:22_0000_000,<br/>data:{paymentId, status:APPROVED, responseCode:00}}

    V->>V: status=PAID, approvalNo 발급(%018d)
    V->>VDB: UPDATE VAN_TRANSACTION
    V-->>C: 200 {tranId, status:PAID, ...}

    MQ->>CL: approved.queue 소비
    CL->>CL: @RabbitListener onApproved()<br/>알림/정산 처리
```

### 2.2 결제 거절 — 잔액부족(51) / 제한카드(62)

```mermaid
sequenceDiagram
    autonumber
    actor C as Client
    participant V as van-service
    participant P as payment-service
    participant PDB as PAY_OWNER

    C->>V: POST /api/van/order
    V->>V: INSERT VAN_TRANSACTION (CREATED)
    V->>P: POST /api/payments

    P->>PDB: SELECT ... FOR UPDATE (PAY_CARD)
    alt 카드 상태 != ACTIVE
        P->>P: DECLINED / responseCode = 62 (제한카드)
    else 잔액 < 요청금액
        P->>P: DECLINED / responseCode = 51 (잔액부족)
    end
    P->>PDB: INSERT PAY_PAYMENT (DECLINED)
    Note over P,PDB: 잔액 차감 없음 · MQ 이벤트 발행 없음

    P-->>V: 200 {data:{status:DECLINED, responseCode:51}}
    V->>V: status = PAY_FAILED
    V-->>C: 200 {status:PAY_FAILED}
```

> **의도한 설계**: 결제 거절은 **비즈니스 정상 결과**이므로 HTTP 500이 아니라 200 + 상태값으로 내려줍니다.
> 거절 건도 `PAY_PAYMENT`에 기록해 "왜 거절됐는지" 추적할 수 있게 했습니다.

### 2.3 중복 결제 차단 (멱등성)

```mermaid
sequenceDiagram
    autonumber
    participant V as van-service
    participant P as payment-service
    participant R as Redis

    V->>P: POST /api/payments (tranId=100) 1차
    P->>R: SETNX pay:tran:100
    R-->>P: true
    P->>P: 정상 승인 처리
    P-->>V: 200 APPROVED

    V->>P: POST /api/payments (tranId=100) 재시도/따닥
    P->>R: SETNX pay:tran:100
    R-->>P: false (이미 존재)
    P->>P: throw BizException(INVALID_REQUEST)
    Note over P: DB 접근 전에 차단 → 이중 차감 방지
    P-->>V: 200 {code:22_1001_000, message:"잘못된 요청", data:null}
    V->>V: data == null → status = PAY_FAILED
```

### 2.4 동시성 제어 — 같은 카드 동시 요청

```mermaid
sequenceDiagram
    autonumber
    participant T1 as Thread-1 (tranId=1)
    participant T2 as Thread-2 (tranId=2)
    participant DB as PAY_CARD (잔액 10000)

    par 동시 도착 (멱등키는 tranId가 달라 둘 다 통과)
        T1->>DB: SELECT ... FOR UPDATE (cardId=61)
        DB-->>T1: 락 획득, 잔액 10000
    and
        T2->>DB: SELECT ... FOR UPDATE (cardId=61)
        Note over T2,DB: 🔒 T1 커밋까지 대기 (BLOCKED)
    end

    T1->>DB: UPDATE 잔액 = 10000 - 7000 = 3000
    T1->>DB: COMMIT (락 해제)
    DB-->>T2: 락 획득, 잔액 3000 (갱신값 읽음)
    T2->>T2: 3000 < 7000 → DECLINED(51)
    Note over T1,T2: 락이 없었다면 둘 다 10000을 읽어<br/>잔액이 마이너스가 됨 (Lost Update)
```

### 2.5 결제 취소

```mermaid
sequenceDiagram
    autonumber
    actor C as Client
    participant V as van-service
    participant VDB as VAN_OWNER
    participant P as payment-service
    participant R as Redis
    participant PDB as PAY_OWNER

    C->>V: POST /api/van/order/cancel/{tranId}
    V->>VDB: SELECT VAN_TRANSACTION
    alt 거래 없음
        V-->>C: 22_1002_000 거래를 찾을 수 없습니다
    else status != PAID
        V-->>C: 22_1001_000 잘못된 요청
    end

    V->>P: POST /api/payments/cancel?paymentId={id}
    P->>R: SETNX pay:payId:{id} (TTL 10s)
    R-->>P: true
    P->>PDB: SELECT PAY_PAYMENT FOR UPDATE
    P->>P: status == APPROVED 검증
    P->>PDB: SELECT PAY_CARD FOR UPDATE
    P->>PDB: UPDATE 잔액 = 잔액 + amount (복원)
    P->>PDB: UPDATE PAY_PAYMENT SET STATUS = CANCELED
    P-->>V: 200 {status:CANCELED}

    V->>VDB: UPDATE VAN_TRANSACTION SET STATUS = CANCELED
    V-->>C: 200 {status:CANCELED}
```

### 2.6 통신 장애 시 처리

```mermaid
sequenceDiagram
    autonumber
    participant V as van-service
    participant P as payment-service (DOWN)
    participant VDB as VAN_OWNER

    V->>VDB: INSERT VAN_TRANSACTION (CREATED)
    V->>P: POST /api/payments
    Note over V,P: socket-timeout 10초 초과 / Connection refused
    P--xV: RestClientException
    V->>V: catch → status = PAY_FAILED
    V->>VDB: UPDATE VAN_TRANSACTION
    V-->>V: log.error("[ERROR] payment call failed")
    Note over V: 예외를 삼켜서 500 대신 PAY_FAILED로 응답<br/>거래 기록은 남으므로 사후 추적 가능
```

> ⚠️ 여기에 **미해결 이슈**가 있습니다. "타임아웃"은 결제 실패가 아니라 **결과를 모르는 상태**입니다.
> PAYMENT는 승인됐는데 응답만 못 받은 경우 VAN은 `PAY_FAILED`, PAYMENT는 `APPROVED`로 갈려
> 잔액만 차감된 채 남습니다. 개선 방향은 [4.2](#42-보강할-점)에 정리했습니다.

### 2.7 CLR 이벤트 소비와 DLQ

```mermaid
sequenceDiagram
    autonumber
    participant P as payment-service
    participant EX as payment.direct.ex
    participant Q as approved.queue
    participant CL as clr-service
    participant DLX as dlExchange
    participant DLQ as dlQueue

    P->>EX: publish(routingKey = "payment.approved")<br/>Jackson2JsonMessageConverter
    EX->>Q: Direct 바인딩 라우팅
    Q->>CL: @RabbitListener(queues="approved.queue")
    alt 처리 성공
        CL->>Q: ACK → 메시지 삭제
    else 처리 실패 (예외 → NACK)
        Q->>DLX: x-dead-letter-exchange
        DLX->>DLQ: dlRoutingKey
        Note over DLQ: 실패 메시지 보관 → 원인 분석 후 재처리
    end
```

---

## 3. API 명세

### 3.1 공통 응답 규격 (`BaseResponse<T>`)

모든 API는 HTTP 200을 반환하고, 성공/실패는 body의 `code`로 판별합니다.

```json
{
  "code": "22_0000_000",
  "message": "SUCCESS",
  "data": { }
}
```

| 필드 | 타입 | 설명 |
|---|---|---|
| `code` | String | `22_0000_000` = 성공, 그 외 오류코드 |
| `message` | String | 사람이 읽는 메시지 |
| `data` | T | 실제 데이터 (오류 시 `null`) |

**오류 코드 (`ErrorCode`)**

| 코드 | 메시지 | 발생 상황 |
|---|---|---|
| `22_0000_000` | 정상 | — |
| `22_1001_000` | 잘못된 요청 | `@Valid` 실패, 멱등키 중복, 상태 전이 불가, 카드 없음 |
| `22_1002_000` | 거래를 찾을 수 없습니다. | VAN 거래 조회 실패 |
| `22_1003_000` | 결제가 거절되었습니다 | (정의됨, 미사용) |
| `22_1004_000` | 결제를 찾을 수 없습니다. | PAYMENT 결제건 조회 실패 (payment-service만) |
| `22_9001_000` | 서버 오류 | 처리되지 않은 예외 |

**결제 응답 코드 (`ResponseCode`)** — 카드사 표준 응답코드 모방

| 코드 | 의미 |
|---|---|
| `00` | 정상승인 |
| `51` | 잔액부족 |
| `62` | 제한카드 (`STATUS != ACTIVE`) |

---

### 3.2 van-service (8081) — `/api/van`

#### `POST /api/van/order` — 주문 생성 + 결제 요청

거래를 생성하고 PAYMENT에 승인을 요청한 뒤, 결과에 따라 거래 상태를 확정합니다.

**Request**

| 필드 | 타입 | 필수 | 검증 규칙 |
|---|---|---|---|
| `userId` | String | ✅ | `@NotBlank`, 13자 이내 |
| `productName` | String | ✅ | `@NotBlank`, 30자 이내 |
| `amount` | Long | ✅ | `@NotNull`, 1 이상, 정수 15자리 이내 |

```json
{ "userId": "chris", "productName": "chocolate", "amount": 5000 }
```

**Response** — `data: VanTransactionResponse`

| 필드 | 타입 | 설명 |
|---|---|---|
| `tranId` | Long | 거래 ID (`SEQ_VAN_TRAN`) |
| `userId` | String | 거래 요청자 |
| `productName` | String | 상품명 |
| `amount` | Long | 결제 요청 금액 |
| `status` | String | `CREATED` / `PAID` / `PAY_FAILED` / `CANCELED` |
| `createdAt` | String | `yyyy-MM-dd'T'HH:mm:ss` |

```json
{
  "code": "22_0000_000", "message": "SUCCESS",
  "data": { "tranId": 12, "userId": "chris", "productName": "chocolate",
            "amount": 5000, "status": "PAID", "createdAt": "2026-07-30T10:12:33" }
}
```

**오류**

| 상황 | code | message |
|---|---|---|
| 검증 실패 | `22_1001_000` | 첫 번째 필드 오류 메시지 (예: `금액은 1원 이상이어야 합니다.`) |
| 결제 거절/통신 실패 | `22_0000_000` | 성공 응답이지만 `status = PAY_FAILED` |

---

#### `POST /api/van/order/cancel/{id}` — 주문 취소

| 파라미터 | 위치 | 타입 | 설명 |
|---|---|---|---|
| `id` | path | Long | 거래 ID (`tranId`) |

- 선행 조건: `status == PAID`
- PAYMENT 취소 성공 시에만 `CANCELED`로 변경 (실패 시 기존 상태 유지)

**오류**

| 상황 | code |
|---|---|
| 거래 없음 | `22_1002_000` |
| `PAID`가 아님 (이미 취소/결제 실패) | `22_1001_000` |

---

#### `GET /api/van/order/{id}` — 주문 단건 조회

| 파라미터 | 위치 | 타입 |
|---|---|---|
| `id` | path | Long |

**Response** — `VanTransactionResponse` (위와 동일) / 없으면 `22_1002_000`

---

#### `GET /api/van/transactions/approval/{approvalNo}` — 승인번호로 조회

`VAN_TRANSACTION`과 `VAN_MEMBER`를 `JOIN FETCH`해 회원 정보까지 한 번에 반환합니다.

| 파라미터 | 위치 | 타입 | 설명 |
|---|---|---|---|
| `approvalNo` | path | String | 승인번호 (`UX_VAN_TRAN_APPROVAL` 유니크 인덱스) |

**Response** — `data: VanTransactionItem`

| 필드 | 타입 | 설명 |
|---|---|---|
| `tranId` | Long | 거래 ID |
| `userId` | String | 거래 요청자 |
| `userName` | String | 회원 이름 (`VAN_MEMBER` 조인) |
| `grade` | String | 회원 등급 `NORMAL` / `VIP` |
| `productName` | String | 상품명 |
| `amount` | Long | 금액 |
| `status` | String | 거래 상태 |
| `approvalNo` | String | 승인번호 |
| `createdAt` | String | 생성 시각 |

---

#### `GET /api/van/transactions` — 주문 목록 조회 (페이징)

| 파라미터 | 타입 | 기본값 | 설명 |
|---|---|---|---|
| `userId` | String | — | 회원 ID 필터 |
| `status` | String | — | 거래 상태 필터 |
| `page` | int | `0` | 페이지 번호 (0-base) |
| `size` | int | `10` | 페이지 크기 |

정렬은 `tranId DESC` 고정입니다.
`userId`가 있으면 `userId` 기준으로만 조회하며, **이때 `status`는 무시됩니다.**

**Response** — `data: VanTransactionItemList`

| 필드 | 타입 | 설명 |
|---|---|---|
| `content` | `VanTransactionItem[]` | 주문 목록 |
| `pageNumber` | int | 현재 페이지 번호 |
| `totalPageNumber` | int | 전체 페이지 수 |
| `totalCount` | long | 전체 건수 |

---

### 3.3 payment-service (8082) — `/api/payments`

> VAN 등 내부 서비스가 호출하는 **내부 API**입니다.

#### `POST /api/payments` — 결제 승인

**Request** — `PaymentRequest`

| 필드 | 타입 | 설명 |
|---|---|---|
| `tranId` | Long | VAN 거래 ID (**멱등키 기준**) |
| `cardId` | Long | 카드 ID |
| `amount` | Long | 승인 요청 금액 |

**처리 순서**

1. Redis `SETNX pay:tran:{tranId}` (TTL 10분) — 실패 시 즉시 `22_1001_000`
2. `PAY_CARD` 비관적 락 조회 (`FOR UPDATE`) — 없으면 `22_1001_000`
3. 검증 → `STATUS != ACTIVE` → `DECLINED/62` / `BALANCE < amount` → `DECLINED/51`
4. 통과 시 잔액 차감 → `APPROVED/00` → `payment.approved` 이벤트 발행
5. `PAY_PAYMENT` INSERT 후 응답

**Response** — `data: PaymentResponse`

| 필드 | 타입 | 설명 |
|---|---|---|
| `paymentId` | Long | 결제 ID (`SEQ_PAY_PAYMENT`) |
| `tranId` | Long | VAN 거래 ID |
| `cardId` | Long | 카드 ID |
| `amount` | Long | 금액 |
| `status` | String | `APPROVED` / `DECLINED` / `CANCELED` / `FAILED` |
| `responseCode` | String | `00` / `51` / `62` |
| `correlationId` | String | 추적 ID |
| `createdAt` | String | `yyyy-MM-dd'T'HH:mm:ss` |

```json
{
  "code": "22_0000_000", "message": "SUCCESS",
  "data": { "paymentId": 8, "tranId": 12, "cardId": 61, "amount": 5000,
            "status": "APPROVED", "responseCode": "00",
            "correlationId": "a1b2c3d4", "createdAt": "2026-07-30T10:12:33" }
}
```

---

#### `POST /api/payments/cancel` — 결제 취소

| 파라미터 | 위치 | 타입 |
|---|---|---|
| `paymentId` | query | Long |

**처리 순서**

1. Redis `SETNX pay:payId:{paymentId}` (TTL 10초) — 실패 시 `22_1001_000`
2. `PAY_PAYMENT` 비관적 락 조회 — 없으면 `22_1004_000`
3. `status == APPROVED` 검증 — 아니면 `22_1001_000`
4. `PAY_CARD` 비관적 락 조회 → 잔액 복원
5. `PAY_PAYMENT.STATUS = CANCELED`

**Response** — `PaymentResponse` (`status: CANCELED`)

---

### 3.4 clr-service (8083)

REST API 없이 **메시지 컨슈머만** 동작합니다.

| 항목 | 값 |
|---|---|
| Queue | `approved.queue` (durable) |
| Exchange | `payment.direct.ex` (Direct) |
| Routing Key | `payment.approved` |
| DLQ | `dlQueue` ← `dlExchange` / `dlRoutingKey` |
| 메시지 포맷 | `Jackson2JsonMessageConverter` (JSON) |

**이벤트 페이로드 — `PaymentEvent`**

| 필드 | 타입 | 설명 |
|---|---|---|
| `paymentId` | Long | 결제 ID |
| `status` | String | `APPROVED` |

추가로 정산용 `payment.topic.ex` (Topic) → `settle.queue` (`payment.*`) 바인딩을 선언해뒀습니다.
(현재 발행·소비 로직은 미구현 상태입니다.)

---

### 3.5 공통 운영 엔드포인트 (3개 서비스 동일)

| Method | Path | 설명 |
|---|---|---|
| GET | `/ping` | 생존 확인 (문자열 반환) |
| GET | `/` | `HelloWorld` |
| GET | `/health` | Actuator health (`show-details=always`) |
| POST | `/shutdown` | Graceful shutdown 트리거 |
| GET | `/swagger-ui.html` | Swagger UI |
| GET | `/v2/api-docs` | Swagger JSON |

---

## 4. 어려웠던 점 · 보강할 점

### 4.1 어려웠던 점

#### ① 제네릭 응답의 타입 소거

`BaseResponse.class`로 결제 응답을 받으니 `data`가 DTO가 아닌 `LinkedHashMap`으로 들어와 캐스팅에서 터졌습니다.
**Java 제네릭은 컴파일 후 타입 정보가 지워진다**는 것을 예외로 겪고 나서야
`ParameterizedTypeReference`가 왜 익명 클래스(`{}`)를 강제하는지 이해했습니다.

```java
// ❌ 타입 소거 → data가 LinkedHashMap 으로 역직렬화됨
restTemplate.exchange(url, POST, entity, BaseResponse.class);

// ✅ 익명 서브클래스로 제네릭 정보를 런타임까지 보존
new ParameterizedTypeReference<BaseResponse<PaymentApproveResponse>>() {}
```

#### ② 멱등성과 동시성은 막아야 할 계층이 다르다

처음엔 Redis 멱등키(`SETNX pay:tran:{tranId}`)만으로 충분하다고 생각했습니다.
하지만 멱등키는 `tranId` 기준이라 **`tranId`가 다르고 `cardId`는 같은** 동시 요청은 전부 통과합니다.
10개 스레드로 같은 카드를 동시에 호출해 잔액이 깨지는 것을 확인한 뒤
비관적 락(`SELECT ... FOR UPDATE`)을 추가했습니다.

| 구분 | 막는 대상 | 수단 |
|---|---|---|
| 멱등성 | 같은 요청이 두 번 들어옴 | Redis `SETNX` |
| 동시성 | 다른 요청이 같은 자원을 경쟁 | 비관적 락 |

---

### 4.2 보강할 점

#### ① MQ Exchange 이름 불일치 — 승인 이벤트가 유실됨

Producer와 Consumer가 서로 다른 Exchange를 보고 있어 **CLR이 이벤트를 전혀 받지 못합니다.**

```java
// PaymentEventPublisher — 발행 대상
rabbitTemplate.convertAndSend("payment.exchange", "payment.approved", event);
                            // ^^^^^^^^^^^^^^^^^ 어디에도 선언되지 않은 이름

// RabbitConfig (payment / clr 양쪽) — 실제 선언되고 바인딩된 이름
public static final String PAYMENT_DIRECT_EX = "payment.direct.ex";
```


#### ② 통신 실패 시 상태 불일치 — 보상 트랜잭션 없음

VAN은 타임아웃을 "결제 실패"로 단정하지만, 타임아웃은 실패가 아니라 **결과를 모르는 상태**입니다.
PAYMENT는 승인됐는데 응답만 못 받은 경우 VAN은 `PAY_FAILED`, PAYMENT는 `APPROVED`로 갈려
**잔액만 차감된 채** 남습니다.

```java
} catch (RestClientException e) {
    vanTransaction.changeStatus(VanStatus.PAY_FAILED);   // ← 결과 미확정인데 실패로 확정
}
```



