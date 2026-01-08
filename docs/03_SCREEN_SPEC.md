# Screen Specification: EV Charger Kiosk

## 개요

본 문서는 EV 충전기 키오스크의 전체 화면 명세를 정의합니다.
각 화면의 구성요소, 상태, 인터랙션, 네비게이션을 상세히 기술합니다.

---

## 화면 목록

| # | 화면명 | Route | 모드 |
|---|--------|-------|------|
| 1 | 대기 화면 | `/idle` | User |
| 2 | 인증 방식 선택 | `/auth/select` | User |
| 3 | 카드 인증 | `/auth/card` | User |
| 4 | QR 인증 | `/auth/qr` | User |
| 5 | 비회원 인증 | `/auth/guest` | User |
| 6 | 커넥터 선택 | `/connector/select` | User |
| 7 | 충전 옵션 선택 | `/charge/option` | User |
| 8 | 결제 확인 | `/payment/confirm` | User |
| 9 | 충전 시작 안내 | `/charge/guide` | User |
| 10 | 충전 중 | `/charging` | User |
| 11 | 충전 완료 | `/charge/complete` | User |
| 12 | 충전 이력 | `/history` | User |
| 13 | 요금 안내 | `/pricing` | User |
| 14 | 고객센터 | `/support` | User |
| 15 | 관리자 로그인 | `/admin/login` | Admin |
| 16 | 관리자 대시보드 | `/admin/dashboard` | Admin |
| 17 | 충전기 제어 | `/admin/control` | Admin |
| 18 | 로그 조회 | `/admin/logs` | Admin |
| 19 | 설정 | `/admin/settings` | Admin |
| 20 | 정산 조회 | `/admin/settlement` | Admin |

---

## 사용자 화면 (User Mode)

### 1. 대기 화면 (Idle Screen)

**Route**: `/idle`

**목적**: 충전기 사용 대기 상태. 사용자 유입 유도.

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ┌─────────────────────────────────────────┐ │
│ │           충전기 상태 표시               │ │
│ │    🟢 사용 가능 / 🔴 사용 중 / ⚠️ 점검   │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │                                         │ │
│ │         광고 / 안내 영역                │ │
│ │        (이미지 슬라이더)                │ │
│ │                                         │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │                                         │ │
│ │     ⚡ 충전 시작하기                    │ │
│ │       (Primary Button)                  │ │
│ │                                         │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│  [요금안내]    [충전이력]    [고객센터]     │
│   (Text)       (Text)        (Text)        │
└─────────────────────────────────────────────┘
```

#### UI State
```kotlin
sealed interface IdleUiState {
    data object Loading : IdleUiState
    data class Ready(
        val chargerStatus: ChargerStatus,
        val connectors: List<ConnectorInfo>,
        val banners: List<Banner>,
        val currentTime: LocalDateTime
    ) : IdleUiState
    data class Unavailable(
        val reason: UnavailableReason,
        val estimatedRecovery: LocalDateTime?
    ) : IdleUiState
}

enum class ChargerStatus {
    AVAILABLE,      // 사용 가능
    IN_USE,         // 사용 중
    MAINTENANCE,    // 점검 중
    OFFLINE         // 오프라인
}
```

#### 인터랙션
| 액션 | 동작 |
|------|------|
| "충전 시작하기" 클릭 | → `/auth/select` 이동 |
| "요금안내" 클릭 | → `/pricing` 이동 |
| "충전이력" 클릭 | → `/auth/select` (인증 후 이력) |
| "고객센터" 클릭 | → `/support` 이동 |
| 화면 상단 5회 연속 터치 | → `/admin/login` 이동 (숨김 진입) |

#### 비고
- 30분 이상 미사용 시 화면 보호기 모드
- 충전기 상태는 5초마다 갱신
- 광고 배너 10초 자동 전환

---

### 2. 인증 방식 선택 (Auth Select Screen)

**Route**: `/auth/select`

**목적**: 사용자 인증 방식 선택

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ◀ 뒤로                        현재시간      │
│                                             │
│              인증 방식을 선택하세요          │
│                                             │
│ ┌───────────────────┐ ┌───────────────────┐ │
│ │                   │ │                   │ │
│ │   💳 회원카드     │ │   💳 신용카드     │ │
│ │                   │ │                   │ │
│ │   카드를 태그     │ │   결제와 동시에   │ │
│ │   해주세요        │ │   충전 시작       │ │
│ └───────────────────┘ └───────────────────┘ │
│                                             │
│ ┌───────────────────┐ ┌───────────────────┐ │
│ │                   │ │                   │ │
│ │   📱 QR 코드      │ │   👤 비회원       │ │
│ │                   │ │                   │ │
│ │   앱에서 QR을     │ │   휴대폰 번호로   │ │
│ │   스캔해주세요    │ │   간편 인증       │ │
│ └───────────────────┘ └───────────────────┘ │
│                                             │
│            60초 후 대기화면으로 돌아갑니다    │
└─────────────────────────────────────────────┘
```

#### UI State
```kotlin
data class AuthSelectUiState(
    val availableAuthMethods: List<AuthMethod>,
    val timeoutSeconds: Int,
    val selectedMethod: AuthMethod?
)

enum class AuthMethod {
    MEMBER_CARD,    // 회원카드
    CREDIT_CARD,    // 신용카드
    QR_CODE,        // QR 인증
    GUEST           // 비회원
}
```

#### 인터랙션
| 액션 | 동작 |
|------|------|
| "회원카드" 선택 | → `/auth/card?type=member` |
| "신용카드" 선택 | → `/auth/card?type=credit` |
| "QR 코드" 선택 | → `/auth/qr` |
| "비회원" 선택 | → `/auth/guest` |
| 뒤로 버튼 | → `/idle` |
| 60초 타임아웃 | → `/idle` 자동 이동 |

---

### 3. 카드 인증 (Card Auth Screen)

**Route**: `/auth/card?type={member|credit}`

**목적**: 카드 태그 대기 및 인증 처리

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ◀ 뒤로                        현재시간      │
│                                             │
│                                             │
│         ┌─────────────────────┐             │
│         │                     │             │
│         │   💳 → [카드리더]   │             │
│         │                     │             │
│         │  카드를 태그해주세요 │             │
│         └─────────────────────┘             │
│                                             │
│              (애니메이션 표시)               │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ ℹ️ 카드 위치 안내                        │ │
│ │ 카드리더기에 카드를 가까이 대주세요       │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│            30초 후 이전화면으로 돌아갑니다   │
└─────────────────────────────────────────────┘
```

#### UI State
```kotlin
sealed interface CardAuthUiState {
    data class Waiting(
        val cardType: CardType,
        val timeoutSeconds: Int
    ) : CardAuthUiState
    
    data object Processing : CardAuthUiState
    
    data class Success(
        val user: AuthenticatedUser
    ) : CardAuthUiState
    
    data class Error(
        val errorType: CardAuthError,
        val message: String,
        val canRetry: Boolean
    ) : CardAuthUiState
}

enum class CardAuthError {
    INVALID_CARD,       // 유효하지 않은 카드
    EXPIRED_CARD,       // 만료된 카드
    BLOCKED_CARD,       // 차단된 카드
    READ_FAILED,        // 읽기 실패
    NETWORK_ERROR,      // 네트워크 오류
    PAYMENT_FAILED      // 결제 실패 (신용카드)
}
```

#### 인터랙션
| 액션 | 동작 |
|------|------|
| 카드 태그 성공 | 인증 처리 → `/connector/select` |
| 카드 태그 실패 | 에러 표시, 재시도 가능 |
| 뒤로 버튼 | → `/auth/select` |
| 30초 타임아웃 | → `/auth/select` |

---

### 4. QR 인증 (QR Auth Screen)

**Route**: `/auth/qr`

**목적**: 모바일 앱 QR 스캔 인증

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ◀ 뒤로                        현재시간      │
│                                             │
│          모바일 앱으로 QR을 스캔하세요       │
│                                             │
│         ┌─────────────────────┐             │
│         │ ▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓ │             │
│         │ ▓▓▓          ▓▓▓ │             │
│         │ ▓▓▓  QR CODE  ▓▓▓ │             │
│         │ ▓▓▓          ▓▓▓ │             │
│         │ ▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓ │             │
│         └─────────────────────┘             │
│                                             │
│           충전소 ID: CHG-2024-001           │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 📱 앱이 없으신가요?                      │ │
│ │    [앱 다운로드 안내]                    │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│            120초 후 이전화면으로 돌아갑니다  │
└─────────────────────────────────────────────┘
```

#### UI State
```kotlin
sealed interface QrAuthUiState {
    data class Displaying(
        val qrCode: String,
        val chargerId: String,
        val expiresIn: Duration,
        val timeoutSeconds: Int
    ) : QrAuthUiState
    
    data object Verifying : QrAuthUiState
    
    data class Success(
        val user: AuthenticatedUser
    ) : QrAuthUiState
    
    data class Error(
        val message: String
    ) : QrAuthUiState
}
```

#### 인터랙션
| 액션 | 동작 |
|------|------|
| QR 스캔 완료 (서버 알림) | → `/connector/select` |
| 뒤로 버튼 | → `/auth/select` |
| 120초 타임아웃 | → `/auth/select` |
| QR 만료 | 자동 재생성 |

---

### 5. 비회원 인증 (Guest Auth Screen)

**Route**: `/auth/guest`

**목적**: 휴대폰 번호로 비회원 인증

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ◀ 뒤로                        현재시간      │
│                                             │
│            휴대폰 번호를 입력해주세요        │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │                                         │ │
│ │         010 - 1234 - 5678               │ │
│ │                                         │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌───┬───┬───┐                              │
│ │ 1 │ 2 │ 3 │                              │
│ ├───┼───┼───┤                              │
│ │ 4 │ 5 │ 6 │     (숫자 키패드)            │
│ ├───┼───┼───┤                              │
│ │ 7 │ 8 │ 9 │                              │
│ ├───┼───┼───┤                              │
│ │ ⌫ │ 0 │ ✓ │                              │
│ └───┴───┴───┘                              │
│                                             │
│ ☑️ 개인정보 수집 및 이용에 동의합니다        │
│   (필수) [내용보기]                         │
│                                             │
└─────────────────────────────────────────────┘
```

#### UI State
```kotlin
data class GuestAuthUiState(
    val phoneNumber: String,
    val isPhoneNumberValid: Boolean,
    val isPrivacyAgreed: Boolean,
    val verificationStep: VerificationStep,
    val verificationCode: String,
    val error: String?
)

enum class VerificationStep {
    INPUT_PHONE,        // 번호 입력
    SENDING_CODE,       // 인증번호 발송 중
    INPUT_CODE,         // 인증번호 입력
    VERIFYING,          // 검증 중
    VERIFIED            // 인증 완료
}
```

#### 인터랙션
| 액션 | 동작 |
|------|------|
| 번호 입력 완료 + 동의 체크 | 인증번호 발송 |
| 인증번호 입력 | 검증 → `/connector/select` |
| 뒤로 버튼 | → `/auth/select` |

---

### 6. 커넥터 선택 (Connector Select Screen)

**Route**: `/connector/select`

**목적**: 사용할 충전 커넥터 선택

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ◀ 뒤로                        현재시간      │
│                                             │
│              충전 커넥터를 선택하세요        │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │  🔌 커넥터 1                            │ │
│ │                                         │ │
│ │  타입: AC 3상 (7kW)                     │ │
│ │  상태: 🟢 사용 가능                     │ │
│ │                                         │ │
│ │  [선택]                                 │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │  🔌 커넥터 2                            │ │
│ │                                         │ │
│ │  타입: DC 차데모 (50kW)                 │ │
│ │  상태: 🔴 사용 중                       │ │
│ │                                         │ │
│ │  [사용불가]                             │ │
│ └─────────────────────────────────────────┘ │
│                                             │
└─────────────────────────────────────────────┘
```

#### UI State
```kotlin
data class ConnectorSelectUiState(
    val connectors: List<ConnectorInfo>,
    val selectedConnectorId: String?
)

data class ConnectorInfo(
    val id: String,
    val type: ConnectorType,
    val powerKw: Double,
    val status: ConnectorStatus
)

enum class ConnectorType {
    AC_SINGLE_PHASE,    // AC 단상
    AC_THREE_PHASE,     // AC 3상
    DC_CHADEMO,         // DC 차데모
    DC_COMBO            // DC 콤보
}

enum class ConnectorStatus {
    AVAILABLE,          // 사용 가능
    IN_USE,             // 사용 중
    RESERVED,           // 예약됨
    FAULT               // 고장
}
```

#### 인터랙션
| 액션 | 동작 |
|------|------|
| 사용 가능 커넥터 선택 | → `/charge/option` |
| 사용 불가 커넥터 선택 | 비활성 (클릭 불가) |
| 뒤로 버튼 | → `/auth/select` |

---

### 7. 충전 옵션 선택 (Charge Option Screen)

**Route**: `/charge/option`

**목적**: 충전량, 금액, 시간 등 충전 옵션 선택

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ◀ 뒤로                        현재시간      │
│                                             │
│              충전 옵션을 선택하세요          │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ ⚡ 완충                                  │ │
│ │    배터리가 가득 찰 때까지 충전           │ │
│ │    예상 시간: 약 4시간                   │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 💰 금액 지정                             │ │
│ │    원하는 금액만큼 충전                   │ │
│ │    ┌──────────────────────────────────┐ │ │
│ │    │ ₩10,000  ₩20,000  ₩30,000  직접입력│ │
│ │    └──────────────────────────────────┘ │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ ⏱️ 시간 지정                             │ │
│ │    원하는 시간만큼 충전                   │ │
│ │    ┌──────────────────────────────────┐ │ │
│ │    │  1시간   2시간   3시간   직접입력  │ │
│ │    └──────────────────────────────────┘ │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│             [다음]                          │
└─────────────────────────────────────────────┘
```

#### UI State
```kotlin
data class ChargeOptionUiState(
    val selectedConnector: ConnectorInfo,
    val selectedOption: ChargeOption?,
    val customAmount: Money?,
    val customDuration: Duration?,
    val estimatedEnergy: Double?,      // kWh
    val estimatedCost: Money?,
    val estimatedDuration: Duration?
)

sealed interface ChargeOption {
    data object FullCharge : ChargeOption
    data class ByAmount(val amount: Money) : ChargeOption
    data class ByDuration(val duration: Duration) : ChargeOption
    data class ByEnergy(val energyKwh: Double) : ChargeOption
}
```

#### 인터랙션
| 액션 | 동작 |
|------|------|
| 옵션 선택 + 다음 | → `/payment/confirm` |
| 금액/시간 직접 입력 | 키패드 표시 |
| 뒤로 버튼 | → `/connector/select` |

---

### 8. 결제 확인 (Payment Confirm Screen)

**Route**: `/payment/confirm`

**목적**: 결제 정보 확인 및 결제 진행

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ◀ 뒤로                        현재시간      │
│                                             │
│              결제 정보를 확인하세요          │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 충전 정보                                │ │
│ ├─────────────────────────────────────────┤ │
│ │ 커넥터      AC 3상 (7kW)                │ │
│ │ 충전 옵션    금액 지정 (₩20,000)         │ │
│ │ 예상 충전량  약 15.4 kWh                 │ │
│ │ 예상 시간    약 2시간 12분               │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 결제 금액                                │ │
│ ├─────────────────────────────────────────┤ │
│ │ 충전 요금                   ₩20,000     │ │
│ │ 할인 (회원)                  -₩2,000    │ │
│ ├─────────────────────────────────────────┤ │
│ │ 최종 결제 금액               ₩18,000    │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │                                         │ │
│ │          💳 결제하기                    │ │
│ │                                         │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ※ 실제 충전량에 따라 정산됩니다             │
└─────────────────────────────────────────────┘
```

#### UI State
```kotlin
sealed interface PaymentConfirmUiState {
    data class Ready(
        val chargeInfo: ChargeInfo,
        val paymentSummary: PaymentSummary,
        val paymentMethod: PaymentMethod?
    ) : PaymentConfirmUiState
    
    data object Processing : PaymentConfirmUiState
    
    data class Success(
        val transactionId: String
    ) : PaymentConfirmUiState
    
    data class Error(
        val errorType: PaymentError,
        val message: String
    ) : PaymentConfirmUiState
}

data class PaymentSummary(
    val chargeAmount: Money,
    val discount: Money,
    val totalAmount: Money
)
```

#### 인터랙션
| 액션 | 동작 |
|------|------|
| 결제하기 클릭 | 결제 처리 → `/charge/guide` |
| 결제 실패 | 에러 표시, 재시도 또는 취소 |
| 뒤로 버튼 | → `/charge/option` |

---

### 9. 충전 시작 안내 (Charge Guide Screen)

**Route**: `/charge/guide`

**목적**: 커넥터 연결 안내

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│                             현재시간        │
│                                             │
│                                             │
│         ┌─────────────────────────┐         │
│         │                         │         │
│         │    🔌 ─────────→ 🚗     │         │
│         │                         │         │
│         │  (연결 애니메이션)      │         │
│         │                         │         │
│         └─────────────────────────┘         │
│                                             │
│                                             │
│        충전 케이블을 차량에 연결해주세요      │
│                                             │
│              커넥터 1번을 사용하세요          │
│                                             │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ ℹ️ 연결 후 자동으로 충전이 시작됩니다     │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│     연결 대기 중... (120초)    [취소]        │
│                                             │
└─────────────────────────────────────────────┘
```

#### UI State
```kotlin
sealed interface ChargeGuideUiState {
    data class WaitingConnection(
        val connectorId: String,
        val timeoutSeconds: Int
    ) : ChargeGuideUiState
    
    data object Connecting : ChargeGuideUiState
    
    data class Connected(
        val sessionId: String
    ) : ChargeGuideUiState
    
    data class Error(
        val message: String
    ) : ChargeGuideUiState
}
```

#### 인터랙션
| 액션 | 동작 |
|------|------|
| 커넥터 연결 감지 | → `/charging` |
| 취소 버튼 | 결제 취소 → `/idle` |
| 120초 타임아웃 | 결제 취소 → `/idle` |

---

### 10. 충전 중 (Charging Screen)

**Route**: `/charging`

**목적**: 실시간 충전 현황 표시

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│                             현재시간        │
│                                             │
│              ⚡ 충전 중...                  │
│                                             │
│         ┌─────────────────────────┐         │
│         │                         │         │
│         │   ████████░░░░  65%     │         │
│         │                         │         │
│         │   (배터리 게이지)       │         │
│         │                         │         │
│         └─────────────────────────┘         │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │                                         │ │
│ │  충전량      12.5 kWh                   │ │
│ │  충전 시간   1시간 47분                 │ │
│ │  현재 출력   6.8 kW                     │ │
│ │  예상 비용   ₩15,200                    │ │
│ │                                         │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │                                         │ │
│ │          🛑 충전 종료                   │ │
│ │                                         │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ 남은 시간: 약 25분 (완충 기준)              │
└─────────────────────────────────────────────┘
```

#### UI State
```kotlin
data class ChargingUiState(
    val session: ChargingSession,
    val realTimeData: RealTimeChargingData,
    val estimatedCompletion: LocalDateTime?,
    val canStop: Boolean
)

data class RealTimeChargingData(
    val energyDelivered: Double,     // kWh
    val currentPower: Double,        // kW
    val voltage: Double,             // V
    val current: Double,             // A
    val batteryLevel: Int,           // %
    val elapsedTime: Duration,
    val estimatedCost: Money
)
```

#### 인터랙션
| 액션 | 동작 |
|------|------|
| 충전 종료 클릭 | 확인 다이얼로그 → 충전 중지 → `/charge/complete` |
| 충전 자동 완료 | → `/charge/complete` |
| 비상 정지 | 즉시 중지 → `/charge/complete` |

---

### 11. 충전 완료 (Charge Complete Screen)

**Route**: `/charge/complete`

**목적**: 충전 결과 및 결제 완료 표시

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│                             현재시간        │
│                                             │
│              ✅ 충전이 완료되었습니다        │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 충전 결과                                │ │
│ ├─────────────────────────────────────────┤ │
│ │ 충전량           15.2 kWh               │ │
│ │ 충전 시간         2시간 10분             │ │
│ │ 평균 출력         7.0 kW                 │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 결제 내역                                │ │
│ ├─────────────────────────────────────────┤ │
│ │ 충전 요금                   ₩18,500     │ │
│ │ 회원 할인                    -₩1,850    │ │
│ ├─────────────────────────────────────────┤ │
│ │ 결제 금액                   ₩16,650     │ │
│ │ 결제 수단            신용카드 ****1234   │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│   [영수증 출력]        [영수증 전송]        │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │                                         │ │
│ │           케이블을 분리해주세요           │ │
│ │                                         │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│           30초 후 대기화면으로 이동          │
└─────────────────────────────────────────────┘
```

#### UI State
```kotlin
data class ChargeCompleteUiState(
    val session: CompletedChargingSession,
    val paymentResult: PaymentResult,
    val receiptOptions: ReceiptOptions,
    val countdownSeconds: Int
)

data class CompletedChargingSession(
    val sessionId: String,
    val totalEnergy: Double,
    val totalDuration: Duration,
    val averagePower: Double,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime
)

data class PaymentResult(
    val chargeAmount: Money,
    val discount: Money,
    val finalAmount: Money,
    val paymentMethod: String,
    val transactionId: String
)
```

#### 인터랙션
| 액션 | 동작 |
|------|------|
| 영수증 출력 | 프린터 출력 |
| 영수증 전송 | 이메일/SMS 입력 다이얼로그 |
| 30초 타임아웃 | → `/idle` |
| 화면 터치 | 타이머 리셋 |

---

### 12. 충전 이력 (History Screen)

**Route**: `/history`

**목적**: 최근 충전 이력 조회

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ◀ 뒤로                        현재시간      │
│                                             │
│              충전 이력                       │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 2024.01.15  14:30                       │ │
│ │ 충전량: 25.3 kWh  |  ₩30,800           │ │
│ │ 충전 시간: 3시간 40분                   │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 2024.01.10  09:15                       │ │
│ │ 충전량: 18.7 kWh  |  ₩22,400           │ │
│ │ 충전 시간: 2시간 40분                   │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 2024.01.05  18:45                       │ │
│ │ 충전량: 30.1 kWh  |  ₩36,100           │ │
│ │ 충전 시간: 4시간 18분                   │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│              [더보기]                        │
│                                             │
└─────────────────────────────────────────────┘
```

#### UI State
```kotlin
data class HistoryUiState(
    val sessions: List<ChargingHistoryItem>,
    val isLoading: Boolean,
    val hasMore: Boolean,
    val error: String?
)

data class ChargingHistoryItem(
    val sessionId: String,
    val date: LocalDateTime,
    val energy: Double,
    val cost: Money,
    val duration: Duration,
    val chargerLocation: String
)
```

---

### 13. 요금 안내 (Pricing Screen)

**Route**: `/pricing`

**목적**: 충전 요금 정보 안내

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ◀ 뒤로                        현재시간      │
│                                             │
│              충전 요금 안내                  │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 기본 요금                                │ │
│ ├─────────────────────────────────────────┤ │
│ │ AC 완속 (7kW)         ₩292.9 / kWh      │ │
│ │ DC 급속 (50kW)        ₩347.2 / kWh      │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 시간대별 요금                            │ │
│ ├─────────────────────────────────────────┤ │
│ │ 경부하 (23:00~09:00)   기본 요금         │ │
│ │ 중간부하               기본 + 10%        │ │
│ │ 최대부하 (10:00~12:00) 기본 + 20%        │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 회원 할인                                │ │
│ ├─────────────────────────────────────────┤ │
│ │ 일반 회원              5% 할인           │ │
│ │ 프리미엄 회원          10% 할인          │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ※ 요금은 한전 요금 기준이며 변동될 수 있습니다 │
└─────────────────────────────────────────────┘
```

---

### 14. 고객센터 (Support Screen)

**Route**: `/support`

**목적**: 고객 지원 연락처 및 FAQ

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ◀ 뒤로                        현재시간      │
│                                             │
│              고객센터                        │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 📞 전화 문의                             │ │
│ │    1588-0000                             │ │
│ │    운영시간: 24시간                       │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 💬 카카오톡 상담                         │ │
│ │    [QR 코드]                             │ │
│ │    @evcharger                            │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ ❓ 자주 묻는 질문                        │ │
│ │ • 충전이 안 될 때는?                     │ │
│ │ • 결제 오류가 발생했어요                 │ │
│ │ • 영수증을 다시 받고 싶어요              │ │
│ │ • 요금이 이상해요                        │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│            충전기 ID: CHG-2024-001          │
└─────────────────────────────────────────────┘
```

---

## 관리자 화면 (Admin Mode)

### 15. 관리자 로그인 (Admin Login Screen)

**Route**: `/admin/login`

**목적**: 관리자 인증

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ◀ 뒤로                        현재시간      │
│                                             │
│              관리자 로그인                   │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │                                         │ │
│ │         비밀번호를 입력하세요            │ │
│ │                                         │ │
│ │           ● ● ● ● ○ ○                  │ │
│ │                                         │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌───┬───┬───┐                              │
│ │ 1 │ 2 │ 3 │                              │
│ ├───┼───┼───┤                              │
│ │ 4 │ 5 │ 6 │                              │
│ ├───┼───┼───┤                              │
│ │ 7 │ 8 │ 9 │                              │
│ ├───┼───┼───┤                              │
│ │ ⌫ │ 0 │ ✓ │                              │
│ └───┴───┴───┘                              │
│                                             │
│         시도 횟수: 0/5                       │
│                                             │
└─────────────────────────────────────────────┘
```

#### UI State
```kotlin
sealed interface AdminLoginUiState {
    data class Input(
        val passwordLength: Int,
        val attemptsRemaining: Int,
        val error: String?
    ) : AdminLoginUiState
    
    data object Authenticating : AdminLoginUiState
    
    data object Success : AdminLoginUiState
    
    data class Locked(
        val unlockTime: LocalDateTime
    ) : AdminLoginUiState
}
```

#### 인터랙션
| 액션 | 동작 |
|------|------|
| 비밀번호 입력 완료 | 인증 → `/admin/dashboard` |
| 5회 실패 | 30분 잠금 |
| 뒤로 버튼 | → `/idle` |

---

### 16. 관리자 대시보드 (Admin Dashboard Screen)

**Route**: `/admin/dashboard`

**목적**: 충전기 상태 요약 및 메뉴

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ 관리자 모드                   [로그아웃]     │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 충전기 상태 요약                         │ │
│ ├─────────────────────────────────────────┤ │
│ │ 커넥터 1: 🟢 정상 (대기)                 │ │
│ │ 커넥터 2: 🟢 정상 (충전중 45%)           │ │
│ │ 통신 상태: 🟢 연결됨                     │ │
│ │ 마지막 동기화: 2분 전                    │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌───────────────────┐ ┌───────────────────┐ │
│ │                   │ │                   │ │
│ │  🎛️ 충전기 제어   │ │  📋 로그 조회     │ │
│ │                   │ │                   │ │
│ └───────────────────┘ └───────────────────┘ │
│                                             │
│ ┌───────────────────┐ ┌───────────────────┐ │
│ │                   │ │                   │ │
│ │  ⚙️ 설정          │ │  💰 정산 조회     │ │
│ │                   │ │                   │ │
│ └───────────────────┘ └───────────────────┘ │
│                                             │
│ 오늘 충전: 12회 (145.3 kWh) / ₩175,200     │
└─────────────────────────────────────────────┘
```

#### UI State
```kotlin
data class AdminDashboardUiState(
    val chargerStatus: ChargerStatusSummary,
    val todayStats: DailyStats,
    val alerts: List<Alert>,
    val lastSyncTime: LocalDateTime
)

data class ChargerStatusSummary(
    val connectors: List<ConnectorStatus>,
    val networkStatus: NetworkStatus,
    val hardwareStatus: HardwareStatus
)

data class DailyStats(
    val sessionCount: Int,
    val totalEnergy: Double,
    val totalRevenue: Money
)
```

---

### 17. 충전기 제어 (Admin Control Screen)

**Route**: `/admin/control`

**목적**: 수동 충전기 제어

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ◀ 대시보드                     현재시간     │
│                                             │
│              충전기 제어                     │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 커넥터 1                                 │ │
│ ├─────────────────────────────────────────┤ │
│ │ 상태: 대기 중                            │ │
│ │ [충전 시작]  [잠금]  [리셋]              │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 커넥터 2                                 │ │
│ ├─────────────────────────────────────────┤ │
│ │ 상태: 충전 중 (45%, 6.8kW)              │ │
│ │ [충전 종료]  [일시정지]                  │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 시스템 제어                              │ │
│ ├─────────────────────────────────────────┤ │
│ │ [전체 리셋]  [비상 정지]  [재부팅]       │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ⚠️ 비상 정지 시 모든 충전이 즉시 중단됩니다  │
└─────────────────────────────────────────────┘
```

---

### 18. 로그 조회 (Admin Logs Screen)

**Route**: `/admin/logs`

**목적**: 이벤트 로그 조회

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ◀ 대시보드                     현재시간     │
│                                             │
│              시스템 로그                     │
│                                             │
│ [전체] [충전] [오류] [인증] [시스템]        │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 14:32:15  [INFO] 충전 시작 - 커넥터1     │ │
│ │ 14:30:02  [INFO] 카드 인증 성공          │ │
│ │ 14:28:45  [WARN] 통신 지연 (2.3s)        │ │
│ │ 12:15:30  [INFO] 충전 완료 - 커넥터2     │ │
│ │ 12:14:20  [ERROR] 결제 실패 - 타임아웃   │ │
│ │ 11:00:00  [INFO] 시스템 시작             │ │
│ │ ...                                      │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ [이전]  1 / 25  [다음]                      │
│                                             │
│ [로그 내보내기]                              │
└─────────────────────────────────────────────┘
```

---

### 19. 설정 (Admin Settings Screen)

**Route**: `/admin/settings`

**목적**: 시스템 설정 변경

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ◀ 대시보드                     현재시간     │
│                                             │
│              시스템 설정                     │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 디스플레이                               │ │
│ ├─────────────────────────────────────────┤ │
│ │ 화면 밝기         ████████░░  80%       │ │
│ │ 화면 보호기       30분 후                │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 오디오                                   │ │
│ ├─────────────────────────────────────────┤ │
│ │ 볼륨              ██████░░░░  60%       │ │
│ │ 음성 안내         [켜짐]                 │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 네트워크                                 │ │
│ ├─────────────────────────────────────────┤ │
│ │ 연결 상태         🟢 연결됨              │ │
│ │ IP 주소           192.168.1.100         │ │
│ │ 서버 주소         api.evcharger.com     │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ [비밀번호 변경]    [초기화]                  │
└─────────────────────────────────────────────┘
```

---

### 20. 정산 조회 (Admin Settlement Screen)

**Route**: `/admin/settlement`

**목적**: 충전/매출 통계 조회

#### 레이아웃
```
┌─────────────────────────────────────────────┐
│ ◀ 대시보드                     현재시간     │
│                                             │
│              정산 조회                       │
│                                             │
│ [오늘]  [이번주]  [이번달]  [기간선택]      │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 2024년 1월 요약                          │ │
│ ├─────────────────────────────────────────┤ │
│ │ 총 충전 횟수         342회               │ │
│ │ 총 충전량            4,215.7 kWh         │ │
│ │ 총 매출              ₩5,127,400          │ │
│ │ 평균 충전량          12.3 kWh/회         │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 커넥터별 현황                            │ │
│ ├─────────────────────────────────────────┤ │
│ │ 커넥터 1 (AC)        187회 / 2,105 kWh  │ │
│ │ 커넥터 2 (DC)        155회 / 2,110 kWh  │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ 일별 추이 (그래프)                       │ │
│ │ █ █ █ █ █ █ █ █ █ █ █ █ █ █ █           │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ [리포트 내보내기]                            │
└─────────────────────────────────────────────┘
```

---

## 공통 컴포넌트

### 헤더
```kotlin
@Composable
fun KioskHeader(
    title: String?,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    showTime: Boolean = true
)
```

### 키패드
```kotlin
@Composable
fun NumericKeypad(
    onKeyClick: (String) -> Unit,
    onBackspace: () -> Unit,
    onConfirm: () -> Unit,
    confirmEnabled: Boolean
)
```

### 상태 표시
```kotlin
@Composable
fun StatusIndicator(
    status: Status,
    label: String
)

enum class Status { SUCCESS, WARNING, ERROR, INFO }
```

### 타이머
```kotlin
@Composable
fun CountdownTimer(
    seconds: Int,
    onTimeout: () -> Unit,
    format: TimerFormat = TimerFormat.MM_SS
)
```

---

## 네비게이션 플로우

```
                                    ┌──────────┐
                                    │   Idle   │
                                    └────┬─────┘
                                         │
                    ┌────────────────────┼────────────────────┐
                    ▼                    ▼                    ▼
              ┌──────────┐        ┌──────────┐         ┌──────────┐
              │ Pricing  │        │Auth Select│        │ Support  │
              └──────────┘        └────┬─────┘         └──────────┘
                                       │
                    ┌──────────┬───────┴───────┬──────────┐
                    ▼          ▼               ▼          ▼
              ┌──────────┐┌──────────┐  ┌──────────┐┌──────────┐
              │Auth Card ││ Auth QR  │  │Auth Guest││ History  │
              └────┬─────┘└────┬─────┘  └────┬─────┘└──────────┘
                   │           │              │
                   └───────────┴──────────────┘
                                  │
                                  ▼
                         ┌──────────────┐
                         │Connector Sel │
                         └──────┬───────┘
                                │
                                ▼
                         ┌──────────────┐
                         │Charge Option │
                         └──────┬───────┘
                                │
                                ▼
                         ┌──────────────┐
                         │Payment Confirm│
                         └──────┬───────┘
                                │
                                ▼
                         ┌──────────────┐
                         │ Charge Guide │
                         └──────┬───────┘
                                │
                                ▼
                         ┌──────────────┐
                         │   Charging   │
                         └──────┬───────┘
                                │
                                ▼
                         ┌──────────────┐
                         │Charge Complete│
                         └──────┬───────┘
                                │
                                ▼
                         ┌──────────────┐
                         │     Idle     │
                         └──────────────┘
```

---

## 다음 문서

- [04_INTERFACE_SPEC.md](./04_INTERFACE_SPEC.md) - 인터페이스 설계서
