# Interface Specification: EV Charger Kiosk

## 개요

본 문서는 EV 충전기 키오스크 애플리케이션의 인터페이스 설계를 정의합니다.
통신 기능 구현 시 이 인터페이스를 구현하면 됩니다.

---

## 1. Domain Layer Interfaces

### 1.1 Entity (도메인 모델)

#### Charger (충전기)
```kotlin
package com.evcharger.kiosk.domain.model

/**
 * 충전기 정보
 */
data class Charger(
    val id: String,
    val name: String,
    val location: Location,
    val status: ChargerStatus,
    val connectors: List<Connector>,
    val operatingHours: OperatingHours,
    val lastUpdated: Instant
)

data class Location(
    val address: String,
    val latitude: Double,
    val longitude: Double
)

enum class ChargerStatus {
    AVAILABLE,      // 사용 가능
    IN_USE,         // 사용 중
    MAINTENANCE,    // 점검 중
    OFFLINE,        // 오프라인
    FAULT           // 고장
}

data class OperatingHours(
    val is24Hours: Boolean,
    val openTime: LocalTime?,
    val closeTime: LocalTime?
)
```

#### Connector (커넥터)
```kotlin
/**
 * 충전 커넥터 정보
 */
data class Connector(
    val id: String,
    val chargerId: String,
    val type: ConnectorType,
    val powerKw: Double,
    val status: ConnectorStatus,
    val currentSession: ChargingSession?
)

enum class ConnectorType(val displayName: String, val isAc: Boolean) {
    AC_SINGLE_PHASE("AC 단상", true),
    AC_THREE_PHASE("AC 3상", true),
    DC_CHADEMO("DC 차데모", false),
    DC_COMBO("DC 콤보", false),
    DC_GB_T("DC GB/T", false)
}

enum class ConnectorStatus {
    AVAILABLE,      // 사용 가능
    PREPARING,      // 준비 중
    CHARGING,       // 충전 중
    SUSPENDED,      // 일시 중지
    FINISHING,      // 종료 중
    RESERVED,       // 예약됨
    UNAVAILABLE,    // 사용 불가
    FAULT           // 고장
}
```

#### ChargingSession (충전 세션)
```kotlin
/**
 * 충전 세션 정보
 */
data class ChargingSession(
    val id: String,
    val chargerId: String,
    val connectorId: String,
    val userId: String?,
    val startTime: Instant,
    val endTime: Instant?,
    val status: ChargingSessionStatus,
    val meterStart: Double,         // 시작 시 미터값 (kWh)
    val meterEnd: Double?,          // 종료 시 미터값 (kWh)
    val energyDelivered: Double,    // 충전량 (kWh)
    val cost: Money?,
    val paymentStatus: PaymentStatus?
)

enum class ChargingSessionStatus {
    STARTING,       // 시작 중
    IN_PROGRESS,    // 진행 중
    STOPPING,       // 종료 중
    COMPLETED,      // 완료
    FAILED,         // 실패
    CANCELLED       // 취소
}

enum class PaymentStatus {
    PENDING,        // 대기
    AUTHORIZED,     // 승인됨
    CAPTURED,       // 결제 완료
    REFUNDED,       // 환불됨
    FAILED          // 실패
}
```

#### User (사용자)
```kotlin
/**
 * 인증된 사용자 정보
 */
data class User(
    val id: String,
    val type: UserType,
    val name: String?,
    val phoneNumber: String?,
    val membershipLevel: MembershipLevel?,
    val discountRate: Double       // 0.0 ~ 1.0
)

enum class UserType {
    MEMBER,         // 회원
    GUEST,          // 비회원
    ADMIN           // 관리자
}

enum class MembershipLevel {
    BASIC,          // 기본
    PREMIUM,        // 프리미엄
    VIP             // VIP
}
```

#### Money (금액)
```kotlin
/**
 * 금액 값 객체
 */
@JvmInline
value class Money(val value: Long) {
    
    operator fun plus(other: Money): Money = Money(value + other.value)
    operator fun minus(other: Money): Money = Money(value - other.value)
    operator fun times(multiplier: Double): Money = Money((value * multiplier).toLong())
    
    fun format(): String = "₩${String.format("%,d", value)}"
    
    companion object {
        val ZERO = Money(0)
        fun of(won: Long): Money = Money(won)
    }
}
```

#### Pricing (요금)
```kotlin
/**
 * 요금 정보
 */
data class Pricing(
    val connectorType: ConnectorType,
    val baseRatePerKwh: Money,
    val timeBasedRates: List<TimeBasedRate>
)

data class TimeBasedRate(
    val startTime: LocalTime,
    val endTime: LocalTime,
    val multiplier: Double,        // 1.0 = 기본 요금, 1.2 = 20% 할증
    val label: String              // "경부하", "중간부하", "최대부하"
)
```

#### RealTimeData (실시간 데이터)
```kotlin
/**
 * 실시간 충전 데이터
 */
data class RealTimeChargingData(
    val sessionId: String,
    val timestamp: Instant,
    val energyDelivered: Double,    // kWh
    val currentPower: Double,       // kW
    val voltage: Double,            // V
    val current: Double,            // A
    val batteryLevel: Int?,         // % (0-100, 차량에서 제공 시)
    val estimatedRemainingTime: Duration?,
    val estimatedCost: Money
)
```

---

### 1.2 Repository Interfaces

#### ChargerRepository
```kotlin
package com.evcharger.kiosk.domain.repository

/**
 * 충전기 데이터 접근 인터페이스
 * 
 * 구현체에서 실제 API 연동 또는 하드웨어 통신을 담당합니다.
 */
interface ChargerRepository {
    
    /**
     * 현재 충전기 정보 조회
     */
    suspend fun getCharger(): Result<Charger>
    
    /**
     * 충전기 상태 실시간 관찰
     * 5초 간격으로 폴링하거나 WebSocket으로 구현
     */
    fun observeChargerStatus(): Flow<ChargerStatus>
    
    /**
     * 특정 커넥터 정보 조회
     */
    suspend fun getConnector(connectorId: String): Result<Connector>
    
    /**
     * 모든 커넥터 상태 실시간 관찰
     */
    fun observeConnectors(): Flow<List<Connector>>
    
    /**
     * 커넥터 상태 실시간 관찰 (개별)
     */
    fun observeConnectorStatus(connectorId: String): Flow<ConnectorStatus>
}
```

#### ChargingRepository
```kotlin
/**
 * 충전 세션 관리 인터페이스
 */
interface ChargingRepository {
    
    /**
     * 충전 시작
     * 
     * @param request 충전 시작 요청
     * @return 생성된 충전 세션
     */
    suspend fun startCharging(request: StartChargingRequest): Result<ChargingSession>
    
    /**
     * 충전 종료
     * 
     * @param sessionId 충전 세션 ID
     * @return 종료된 충전 세션
     */
    suspend fun stopCharging(sessionId: String): Result<ChargingSession>
    
    /**
     * 현재 진행 중인 충전 세션 조회
     */
    suspend fun getCurrentSession(connectorId: String): Result<ChargingSession?>
    
    /**
     * 충전 세션 상태 실시간 관찰
     */
    fun observeSession(sessionId: String): Flow<ChargingSession>
    
    /**
     * 실시간 충전 데이터 관찰
     */
    fun observeRealTimeData(sessionId: String): Flow<RealTimeChargingData>
    
    /**
     * 충전 이력 조회
     * 
     * @param userId 사용자 ID
     * @param limit 조회 개수
     * @param offset 시작 위치
     */
    suspend fun getChargingHistory(
        userId: String,
        limit: Int = 20,
        offset: Int = 0
    ): Result<List<ChargingSession>>
}

data class StartChargingRequest(
    val connectorId: String,
    val userId: String?,
    val chargeOption: ChargeOption,
    val paymentMethod: PaymentMethod?
)

sealed interface ChargeOption {
    data object FullCharge : ChargeOption
    data class ByAmount(val amount: Money) : ChargeOption
    data class ByDuration(val duration: Duration) : ChargeOption
    data class ByEnergy(val energyKwh: Double) : ChargeOption
}
```

#### AuthRepository
```kotlin
/**
 * 인증 관리 인터페이스
 */
interface AuthRepository {
    
    /**
     * 회원카드 인증
     * 
     * @param cardId 카드 ID (카드 리더기에서 읽은 값)
     */
    suspend fun authenticateByMemberCard(cardId: String): Result<User>
    
    /**
     * 신용카드 인증 및 결제 준비
     * 
     * @param cardData 암호화된 카드 데이터
     */
    suspend fun authenticateByCreditCard(cardData: EncryptedCardData): Result<User>
    
    /**
     * QR 코드 생성 (앱에서 스캔용)
     */
    suspend fun generateQrCode(): Result<QrAuthSession>
    
    /**
     * QR 인증 상태 확인 (폴링 또는 WebSocket)
     */
    fun observeQrAuthStatus(sessionId: String): Flow<QrAuthStatus>
    
    /**
     * 비회원 인증 - 인증번호 발송
     */
    suspend fun sendVerificationCode(phoneNumber: String): Result<Unit>
    
    /**
     * 비회원 인증 - 인증번호 확인
     */
    suspend fun verifyCode(phoneNumber: String, code: String): Result<User>
    
    /**
     * 관리자 인증
     */
    suspend fun authenticateAdmin(password: String): Result<User>
    
    /**
     * 로그아웃
     */
    suspend fun logout(): Result<Unit>
    
    /**
     * 현재 인증된 사용자 조회
     */
    suspend fun getCurrentUser(): Result<User?>
}

data class EncryptedCardData(
    val encryptedPan: String,
    val encryptedExpiry: String,
    val encryptedCvv: String
)

data class QrAuthSession(
    val sessionId: String,
    val qrCodeData: String,
    val expiresAt: Instant
)

enum class QrAuthStatus {
    PENDING,        // 대기 중
    SCANNED,        // 스캔됨 (인증 진행 중)
    AUTHENTICATED,  // 인증 완료
    EXPIRED,        // 만료
    FAILED          // 실패
}
```

#### PaymentRepository
```kotlin
/**
 * 결제 관리 인터페이스
 */
interface PaymentRepository {
    
    /**
     * 결제 예상 금액 계산
     */
    suspend fun calculateEstimate(
        connectorId: String,
        chargeOption: ChargeOption,
        user: User?
    ): Result<PaymentEstimate>
    
    /**
     * 결제 사전 승인 (충전 시작 전)
     */
    suspend fun authorizePayment(request: PaymentAuthRequest): Result<PaymentAuthorization>
    
    /**
     * 결제 확정 (충전 완료 후)
     */
    suspend fun capturePayment(
        authorizationId: String,
        finalAmount: Money
    ): Result<PaymentResult>
    
    /**
     * 결제 취소
     */
    suspend fun cancelPayment(authorizationId: String): Result<Unit>
    
    /**
     * 영수증 발급
     */
    suspend fun issueReceipt(
        sessionId: String,
        method: ReceiptMethod
    ): Result<Receipt>
}

data class PaymentEstimate(
    val chargeAmount: Money,
    val discount: Money,
    val totalAmount: Money,
    val estimatedEnergy: Double,
    val estimatedDuration: Duration
)

data class PaymentAuthRequest(
    val userId: String?,
    val amount: Money,
    val paymentMethod: PaymentMethod
)

sealed interface PaymentMethod {
    data class CreditCard(val authData: EncryptedCardData) : PaymentMethod
    data class MemberCard(val cardId: String) : PaymentMethod
    data class Mobile(val phoneNumber: String) : PaymentMethod
}

data class PaymentAuthorization(
    val id: String,
    val amount: Money,
    val expiresAt: Instant
)

data class PaymentResult(
    val transactionId: String,
    val amount: Money,
    val paymentMethod: String,
    val timestamp: Instant
)

sealed interface ReceiptMethod {
    data object Print : ReceiptMethod
    data class Email(val email: String) : ReceiptMethod
    data class Sms(val phoneNumber: String) : ReceiptMethod
}

data class Receipt(
    val id: String,
    val sessionId: String,
    val content: String,
    val issuedAt: Instant
)
```

#### SettingsRepository
```kotlin
/**
 * 시스템 설정 관리 인터페이스
 */
interface SettingsRepository {
    
    /**
     * 디스플레이 설정 조회/저장
     */
    suspend fun getDisplaySettings(): Result<DisplaySettings>
    suspend fun saveDisplaySettings(settings: DisplaySettings): Result<Unit>
    
    /**
     * 오디오 설정 조회/저장
     */
    suspend fun getAudioSettings(): Result<AudioSettings>
    suspend fun saveAudioSettings(settings: AudioSettings): Result<Unit>
    
    /**
     * 네트워크 상태 조회
     */
    suspend fun getNetworkStatus(): Result<NetworkStatus>
    
    /**
     * 관리자 비밀번호 변경
     */
    suspend fun changeAdminPassword(
        currentPassword: String,
        newPassword: String
    ): Result<Unit>
    
    /**
     * 시스템 초기화
     */
    suspend fun resetToDefault(): Result<Unit>
}

data class DisplaySettings(
    val brightness: Int,            // 0-100
    val screenSaverTimeout: Duration
)

data class AudioSettings(
    val volume: Int,                // 0-100
    val voiceGuidanceEnabled: Boolean
)

data class NetworkStatus(
    val isConnected: Boolean,
    val ipAddress: String?,
    val serverUrl: String,
    val lastSyncTime: Instant?
)
```

#### AdminRepository
```kotlin
/**
 * 관리자 기능 인터페이스
 */
interface AdminRepository {
    
    /**
     * 시스템 로그 조회
     */
    suspend fun getLogs(
        filter: LogFilter,
        limit: Int = 50,
        offset: Int = 0
    ): Result<List<SystemLog>>
    
    /**
     * 정산 데이터 조회
     */
    suspend fun getSettlement(
        startDate: LocalDate,
        endDate: LocalDate
    ): Result<SettlementSummary>
    
    /**
     * 커넥터 수동 제어
     */
    suspend fun controlConnector(
        connectorId: String,
        command: ConnectorCommand
    ): Result<Unit>
    
    /**
     * 시스템 재부팅
     */
    suspend fun rebootSystem(): Result<Unit>
    
    /**
     * 비상 정지
     */
    suspend fun emergencyStop(): Result<Unit>
}

data class LogFilter(
    val level: LogLevel?,
    val category: LogCategory?,
    val startTime: Instant?,
    val endTime: Instant?
)

enum class LogLevel { DEBUG, INFO, WARN, ERROR }
enum class LogCategory { CHARGING, AUTH, PAYMENT, SYSTEM, HARDWARE }

data class SystemLog(
    val id: String,
    val timestamp: Instant,
    val level: LogLevel,
    val category: LogCategory,
    val message: String,
    val metadata: Map<String, String>?
)

data class SettlementSummary(
    val period: ClosedRange<LocalDate>,
    val totalSessions: Int,
    val totalEnergy: Double,
    val totalRevenue: Money,
    val averageEnergyPerSession: Double,
    val connectorBreakdown: List<ConnectorSettlement>,
    val dailyBreakdown: List<DailySettlement>
)

data class ConnectorSettlement(
    val connectorId: String,
    val connectorType: ConnectorType,
    val sessionCount: Int,
    val energy: Double,
    val revenue: Money
)

data class DailySettlement(
    val date: LocalDate,
    val sessionCount: Int,
    val energy: Double,
    val revenue: Money
)

enum class ConnectorCommand {
    ENABLE,         // 활성화
    DISABLE,        // 비활성화
    RESET,          // 리셋
    UNLOCK          // 잠금 해제
}
```

---

### 1.3 UseCase Interfaces

#### 충전 관련 UseCase
```kotlin
package com.evcharger.kiosk.domain.usecase.charging

/**
 * 충전 시작 UseCase
 */
interface StartChargingUseCase {
    suspend operator fun invoke(
        connectorId: String,
        userId: String?,
        chargeOption: ChargeOption,
        paymentAuthorization: PaymentAuthorization?
    ): Result<ChargingSession>
}

/**
 * 충전 종료 UseCase
 */
interface StopChargingUseCase {
    suspend operator fun invoke(sessionId: String): Result<ChargingSession>
}

/**
 * 충전 상태 조회 UseCase
 */
interface GetChargingStatusUseCase {
    operator fun invoke(sessionId: String): Flow<ChargingSession>
}

/**
 * 실시간 충전 데이터 조회 UseCase
 */
interface GetRealTimeDataUseCase {
    operator fun invoke(sessionId: String): Flow<RealTimeChargingData>
}

/**
 * 충전 이력 조회 UseCase
 */
interface GetChargingHistoryUseCase {
    suspend operator fun invoke(
        userId: String,
        page: Int = 0,
        pageSize: Int = 20
    ): Result<List<ChargingSession>>
}

/**
 * 예상 충전 비용 계산 UseCase
 */
interface CalculateChargingEstimateUseCase {
    suspend operator fun invoke(
        connectorId: String,
        chargeOption: ChargeOption,
        user: User?
    ): Result<PaymentEstimate>
}
```

#### 인증 관련 UseCase
```kotlin
package com.evcharger.kiosk.domain.usecase.auth

/**
 * 회원카드 인증 UseCase
 */
interface AuthenticateByCardUseCase {
    suspend operator fun invoke(cardId: String): Result<User>
}

/**
 * QR 인증 세션 시작 UseCase
 */
interface StartQrAuthUseCase {
    suspend operator fun invoke(): Result<QrAuthSession>
}

/**
 * QR 인증 상태 관찰 UseCase
 */
interface ObserveQrAuthUseCase {
    operator fun invoke(sessionId: String): Flow<QrAuthStatus>
}

/**
 * 비회원 인증 - 인증번호 발송 UseCase
 */
interface SendVerificationCodeUseCase {
    suspend operator fun invoke(phoneNumber: String): Result<Unit>
}

/**
 * 비회원 인증 - 인증번호 확인 UseCase
 */
interface VerifyCodeUseCase {
    suspend operator fun invoke(
        phoneNumber: String, 
        code: String
    ): Result<User>
}

/**
 * 관리자 인증 UseCase
 */
interface AuthenticateAdminUseCase {
    suspend operator fun invoke(password: String): Result<User>
}
```

#### 결제 관련 UseCase
```kotlin
package com.evcharger.kiosk.domain.usecase.payment

/**
 * 결제 사전 승인 UseCase
 */
interface AuthorizePaymentUseCase {
    suspend operator fun invoke(
        userId: String?,
        amount: Money,
        paymentMethod: PaymentMethod
    ): Result<PaymentAuthorization>
}

/**
 * 결제 확정 UseCase
 */
interface CapturePaymentUseCase {
    suspend operator fun invoke(
        authorizationId: String,
        finalAmount: Money
    ): Result<PaymentResult>
}

/**
 * 영수증 발급 UseCase
 */
interface IssueReceiptUseCase {
    suspend operator fun invoke(
        sessionId: String,
        method: ReceiptMethod
    ): Result<Receipt>
}
```

---

## 2. Data Layer Interfaces

### 2.1 DataSource Interfaces

#### ChargerDataSource
```kotlin
package com.evcharger.kiosk.data.datasource

/**
 * 충전기 데이터 소스 인터페이스
 * Remote(API), Local(Cache), Hardware 구현체를 가질 수 있음
 */
interface ChargerDataSource {
    suspend fun getCharger(chargerId: String): ChargerDto
    suspend fun getConnectors(chargerId: String): List<ConnectorDto>
    fun observeChargerStatus(chargerId: String): Flow<ChargerStatusDto>
    fun observeConnectorStatus(connectorId: String): Flow<ConnectorStatusDto>
}

/**
 * 원격 API 데이터 소스
 */
interface ChargerRemoteDataSource : ChargerDataSource {
    suspend fun syncChargerData(chargerId: String): ChargerDto
}

/**
 * 로컬 캐시 데이터 소스
 */
interface ChargerLocalDataSource {
    suspend fun saveCharger(charger: ChargerDto)
    suspend fun getCharger(chargerId: String): ChargerDto?
    suspend fun clear()
}

/**
 * 하드웨어 통신 데이터 소스 (OCPP 등)
 */
interface ChargerHardwareDataSource {
    fun observeHardwareStatus(): Flow<HardwareStatusDto>
    suspend fun sendCommand(command: HardwareCommandDto): HardwareResponseDto
}
```

#### ChargingDataSource
```kotlin
/**
 * 충전 세션 데이터 소스
 */
interface ChargingDataSource {
    suspend fun startSession(request: StartSessionRequestDto): ChargingSessionDto
    suspend fun stopSession(sessionId: String): ChargingSessionDto
    suspend fun getSession(sessionId: String): ChargingSessionDto?
    fun observeSession(sessionId: String): Flow<ChargingSessionDto>
    fun observeMeterValues(sessionId: String): Flow<MeterValueDto>
    suspend fun getHistory(
        userId: String,
        limit: Int,
        offset: Int
    ): List<ChargingSessionDto>
}
```

#### AuthDataSource
```kotlin
/**
 * 인증 데이터 소스
 */
interface AuthDataSource {
    suspend fun authenticateCard(cardId: String): UserDto
    suspend fun authenticateCreditCard(cardData: EncryptedCardDataDto): UserDto
    suspend fun generateQrSession(): QrAuthSessionDto
    fun observeQrAuth(sessionId: String): Flow<QrAuthStatusDto>
    suspend fun sendSmsCode(phoneNumber: String)
    suspend fun verifySmsCode(phoneNumber: String, code: String): UserDto
    suspend fun authenticateAdmin(password: String): UserDto
}
```

#### PaymentDataSource
```kotlin
/**
 * 결제 데이터 소스
 */
interface PaymentDataSource {
    suspend fun calculateEstimate(request: EstimateRequestDto): PaymentEstimateDto
    suspend fun authorizePayment(request: PaymentAuthRequestDto): PaymentAuthDto
    suspend fun capturePayment(authId: String, amount: Long): PaymentResultDto
    suspend fun cancelPayment(authId: String)
    suspend fun issueReceipt(sessionId: String, method: String): ReceiptDto
}
```

### 2.2 DTO (Data Transfer Objects)

#### Charger DTOs
```kotlin
package com.evcharger.kiosk.data.dto

@Serializable
data class ChargerDto(
    @SerialName("charger_id") val chargerId: String,
    @SerialName("name") val name: String,
    @SerialName("location") val location: LocationDto,
    @SerialName("status") val status: String,
    @SerialName("connectors") val connectors: List<ConnectorDto>,
    @SerialName("operating_hours") val operatingHours: OperatingHoursDto,
    @SerialName("updated_at") val updatedAt: String
)

@Serializable
data class LocationDto(
    @SerialName("address") val address: String,
    @SerialName("lat") val latitude: Double,
    @SerialName("lng") val longitude: Double
)

@Serializable
data class ConnectorDto(
    @SerialName("connector_id") val connectorId: String,
    @SerialName("charger_id") val chargerId: String,
    @SerialName("type") val type: String,
    @SerialName("power_kw") val powerKw: Double,
    @SerialName("status") val status: String
)

@Serializable
data class OperatingHoursDto(
    @SerialName("is_24_hours") val is24Hours: Boolean,
    @SerialName("open_time") val openTime: String?,
    @SerialName("close_time") val closeTime: String?
)
```

#### Session DTOs
```kotlin
@Serializable
data class ChargingSessionDto(
    @SerialName("session_id") val sessionId: String,
    @SerialName("charger_id") val chargerId: String,
    @SerialName("connector_id") val connectorId: String,
    @SerialName("user_id") val userId: String?,
    @SerialName("start_time") val startTime: String,
    @SerialName("end_time") val endTime: String?,
    @SerialName("status") val status: String,
    @SerialName("meter_start") val meterStart: Double,
    @SerialName("meter_end") val meterEnd: Double?,
    @SerialName("energy_kwh") val energyKwh: Double,
    @SerialName("cost") val cost: Long?,
    @SerialName("payment_status") val paymentStatus: String?
)

@Serializable
data class MeterValueDto(
    @SerialName("session_id") val sessionId: String,
    @SerialName("timestamp") val timestamp: String,
    @SerialName("energy_kwh") val energyKwh: Double,
    @SerialName("power_kw") val powerKw: Double,
    @SerialName("voltage") val voltage: Double,
    @SerialName("current") val current: Double,
    @SerialName("soc") val stateOfCharge: Int?
)

@Serializable
data class StartSessionRequestDto(
    @SerialName("connector_id") val connectorId: String,
    @SerialName("user_id") val userId: String?,
    @SerialName("charge_option") val chargeOption: ChargeOptionDto,
    @SerialName("payment_auth_id") val paymentAuthId: String?
)

@Serializable
data class ChargeOptionDto(
    @SerialName("type") val type: String,  // "full", "amount", "duration", "energy"
    @SerialName("value") val value: Double?
)
```

#### Auth DTOs
```kotlin
@Serializable
data class UserDto(
    @SerialName("user_id") val userId: String,
    @SerialName("type") val type: String,
    @SerialName("name") val name: String?,
    @SerialName("phone") val phoneNumber: String?,
    @SerialName("membership") val membershipLevel: String?,
    @SerialName("discount_rate") val discountRate: Double
)

@Serializable
data class QrAuthSessionDto(
    @SerialName("session_id") val sessionId: String,
    @SerialName("qr_data") val qrData: String,
    @SerialName("expires_at") val expiresAt: String
)

@Serializable
data class EncryptedCardDataDto(
    @SerialName("pan") val encryptedPan: String,
    @SerialName("expiry") val encryptedExpiry: String,
    @SerialName("cvv") val encryptedCvv: String
)
```

#### Payment DTOs
```kotlin
@Serializable
data class PaymentEstimateDto(
    @SerialName("charge_amount") val chargeAmount: Long,
    @SerialName("discount") val discount: Long,
    @SerialName("total") val totalAmount: Long,
    @SerialName("estimated_energy") val estimatedEnergy: Double,
    @SerialName("estimated_duration_sec") val estimatedDurationSec: Long
)

@Serializable
data class PaymentAuthRequestDto(
    @SerialName("user_id") val userId: String?,
    @SerialName("amount") val amount: Long,
    @SerialName("method") val method: PaymentMethodDto
)

@Serializable
data class PaymentMethodDto(
    @SerialName("type") val type: String,  // "credit_card", "member_card", "mobile"
    @SerialName("data") val data: String
)

@Serializable
data class PaymentAuthDto(
    @SerialName("auth_id") val authId: String,
    @SerialName("amount") val amount: Long,
    @SerialName("expires_at") val expiresAt: String
)

@Serializable
data class PaymentResultDto(
    @SerialName("transaction_id") val transactionId: String,
    @SerialName("amount") val amount: Long,
    @SerialName("method") val paymentMethod: String,
    @SerialName("timestamp") val timestamp: String
)

@Serializable
data class ReceiptDto(
    @SerialName("receipt_id") val receiptId: String,
    @SerialName("session_id") val sessionId: String,
    @SerialName("content") val content: String,
    @SerialName("issued_at") val issuedAt: String
)
```

### 2.3 Mapper Functions

```kotlin
package com.evcharger.kiosk.data.mapper

// Charger Mappers
fun ChargerDto.toEntity(): Charger = Charger(
    id = chargerId,
    name = name,
    location = location.toEntity(),
    status = ChargerStatus.valueOf(status.uppercase()),
    connectors = connectors.map { it.toEntity() },
    operatingHours = operatingHours.toEntity(),
    lastUpdated = Instant.parse(updatedAt)
)

fun LocationDto.toEntity(): Location = Location(
    address = address,
    latitude = latitude,
    longitude = longitude
)

fun ConnectorDto.toEntity(): Connector = Connector(
    id = connectorId,
    chargerId = chargerId,
    type = ConnectorType.valueOf(type.uppercase()),
    powerKw = powerKw,
    status = ConnectorStatus.valueOf(status.uppercase()),
    currentSession = null
)

// Session Mappers
fun ChargingSessionDto.toEntity(): ChargingSession = ChargingSession(
    id = sessionId,
    chargerId = chargerId,
    connectorId = connectorId,
    userId = userId,
    startTime = Instant.parse(startTime),
    endTime = endTime?.let { Instant.parse(it) },
    status = ChargingSessionStatus.valueOf(status.uppercase()),
    meterStart = meterStart,
    meterEnd = meterEnd,
    energyDelivered = energyKwh,
    cost = cost?.let { Money.of(it) },
    paymentStatus = paymentStatus?.let { PaymentStatus.valueOf(it.uppercase()) }
)

fun MeterValueDto.toEntity(): RealTimeChargingData = RealTimeChargingData(
    sessionId = sessionId,
    timestamp = Instant.parse(timestamp),
    energyDelivered = energyKwh,
    currentPower = powerKw,
    voltage = voltage,
    current = current,
    batteryLevel = stateOfCharge,
    estimatedRemainingTime = null,  // 별도 계산 필요
    estimatedCost = Money.ZERO      // 별도 계산 필요
)

// User Mappers
fun UserDto.toEntity(): User = User(
    id = userId,
    type = UserType.valueOf(type.uppercase()),
    name = name,
    phoneNumber = phoneNumber,
    membershipLevel = membershipLevel?.let { MembershipLevel.valueOf(it.uppercase()) },
    discountRate = discountRate
)

// Reverse Mappers (Entity to DTO)
fun ChargeOption.toDto(): ChargeOptionDto = when (this) {
    is ChargeOption.FullCharge -> ChargeOptionDto("full", null)
    is ChargeOption.ByAmount -> ChargeOptionDto("amount", amount.value.toDouble())
    is ChargeOption.ByDuration -> ChargeOptionDto("duration", duration.inWholeSeconds.toDouble())
    is ChargeOption.ByEnergy -> ChargeOptionDto("energy", energyKwh)
}
```

---

## 3. API Contract (참고용)

실제 API 연동 시 참고할 수 있는 엔드포인트 예시입니다.

### Base URL
```
https://api.evcharger.example.com/v1
```

### Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/chargers/{id}` | 충전기 정보 조회 |
| GET | `/chargers/{id}/connectors` | 커넥터 목록 조회 |
| GET | `/chargers/{id}/status` | 충전기 상태 조회 |
| POST | `/sessions` | 충전 세션 시작 |
| POST | `/sessions/{id}/stop` | 충전 종료 |
| GET | `/sessions/{id}` | 세션 정보 조회 |
| GET | `/sessions/{id}/meter` | 실시간 미터값 조회 |
| GET | `/users/{id}/sessions` | 충전 이력 조회 |
| POST | `/auth/card` | 카드 인증 |
| POST | `/auth/qr` | QR 세션 생성 |
| GET | `/auth/qr/{sessionId}` | QR 인증 상태 조회 |
| POST | `/auth/sms/send` | 인증번호 발송 |
| POST | `/auth/sms/verify` | 인증번호 확인 |
| POST | `/payments/authorize` | 결제 사전 승인 |
| POST | `/payments/{authId}/capture` | 결제 확정 |
| POST | `/payments/{authId}/cancel` | 결제 취소 |

### WebSocket

실시간 데이터 스트리밍:
```
wss://api.evcharger.example.com/v1/ws
```

Topics:
- `charger/{chargerId}/status` - 충전기 상태
- `connector/{connectorId}/status` - 커넥터 상태
- `session/{sessionId}/meter` - 실시간 충전 데이터
- `qr/{sessionId}/auth` - QR 인증 상태

---

## 4. Mock Implementation Guide

개발/테스트용 Mock 구현체 작성 가이드:

### FakeChargerRepository 예시
```kotlin
class FakeChargerRepository : ChargerRepository {
    
    private val charger = Charger(
        id = "CHG-001",
        name = "테스트 충전기",
        location = Location("서울시 강남구 테헤란로 123", 37.5, 127.0),
        status = ChargerStatus.AVAILABLE,
        connectors = listOf(
            Connector("CON-001", "CHG-001", ConnectorType.AC_THREE_PHASE, 7.0, ConnectorStatus.AVAILABLE, null),
            Connector("CON-002", "CHG-001", ConnectorType.DC_COMBO, 50.0, ConnectorStatus.AVAILABLE, null)
        ),
        operatingHours = OperatingHours(true, null, null),
        lastUpdated = Instant.now()
    )
    
    private val _chargerStatus = MutableStateFlow(ChargerStatus.AVAILABLE)
    
    override suspend fun getCharger(): Result<Charger> = Result.success(charger)
    
    override fun observeChargerStatus(): Flow<ChargerStatus> = _chargerStatus.asStateFlow()
    
    override suspend fun getConnector(connectorId: String): Result<Connector> =
        charger.connectors.find { it.id == connectorId }
            ?.let { Result.success(it) }
            ?: Result.failure(NoSuchElementException("Connector not found"))
    
    override fun observeConnectors(): Flow<List<Connector>> = flowOf(charger.connectors)
    
    override fun observeConnectorStatus(connectorId: String): Flow<ConnectorStatus> =
        flowOf(ConnectorStatus.AVAILABLE)
    
    // Test helpers
    fun setChargerStatus(status: ChargerStatus) {
        _chargerStatus.value = status
    }
}
```

---

## 5. 구현 체크리스트

### Repository 구현 시
- [ ] 모든 메서드가 `Result` 또는 `Flow`를 반환하는지 확인
- [ ] 에러 처리가 적절히 되어 있는지 확인
- [ ] 네트워크 에러, 타임아웃 처리
- [ ] 재시도 로직 필요 여부 검토

### DataSource 구현 시
- [ ] API 응답 매핑이 올바른지 확인
- [ ] 캐싱 전략 수립 (필요 시)
- [ ] 오프라인 모드 대응 (필요 시)

### 테스트 시
- [ ] Fake/Mock 구현체로 단위 테스트
- [ ] Repository 통합 테스트
- [ ] UseCase 테스트

---

## 다음 단계

1. Android 프로젝트 스캐폴딩
2. Domain Layer 구현 (Entity, Repository Interface)
3. Data Layer 구현 (DTO, Mapper, Fake Repository)
4. Presentation Layer 구현
5. 실제 통신 구현 (자사에서 진행)
