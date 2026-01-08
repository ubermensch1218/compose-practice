# Architecture Document: EV Charger Kiosk

## 1. 아키텍처 개요

본 프로젝트는 **Clean Architecture**를 기반으로 설계되며, 다음 원칙을 준수합니다:

1. **의존성 규칙 (Dependency Rule)**: 외부 레이어는 내부 레이어에 의존하며, 그 반대는 불가
2. **관심사의 분리 (Separation of Concerns)**: 각 레이어는 명확한 책임을 가짐
3. **테스트 가능성 (Testability)**: 모든 비즈니스 로직은 프레임워크 없이 테스트 가능
4. **독립성 (Independence)**: UI, DB, 외부 시스템 변경이 비즈니스 로직에 영향 없음

---

## 2. 레이어 구조

```
┌─────────────────────────────────────────────────────────────────┐
│                      Presentation Layer                          │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────────┐  │
│  │   Compose   │  │  ViewModel  │  │       UI State          │  │
│  │     UI      │  │             │  │    (StateFlow)          │  │
│  └─────────────┘  └─────────────┘  └─────────────────────────┘  │
├─────────────────────────────────────────────────────────────────┤
│                        Domain Layer                              │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────────┐  │
│  │   Entity    │  │   UseCase   │  │  Repository Interface   │  │
│  │  (Models)   │  │ (Interface) │  │                         │  │
│  └─────────────┘  └─────────────┘  └─────────────────────────┘  │
├─────────────────────────────────────────────────────────────────┤
│                         Data Layer                               │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────────┐  │
│  │ Repository  │  │     DTO     │  │      DataSource         │  │
│  │   (Impl)    │  │             │  │  (Remote/Local/Mock)    │  │
│  └─────────────┘  └─────────────┘  └─────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

---

## 3. 레이어별 상세

### 3.1 Domain Layer (핵심 비즈니스 로직)

**위치**: `domain/`

**책임**:
- 비즈니스 규칙 정의
- 외부 의존성 없음 (순수 Kotlin)
- 다른 레이어에서 참조됨

**구성요소**:

| 구성요소 | 설명 | 예시 |
|----------|------|------|
| Entity | 핵심 비즈니스 모델 | `Charger`, `ChargingSession`, `User` |
| UseCase | 단일 비즈니스 액션 | `StartChargingUseCase`, `GetChargerStatusUseCase` |
| Repository Interface | 데이터 접근 추상화 | `ChargerRepository`, `PaymentRepository` |
| Exception | 도메인 예외 | `ChargingException`, `AuthException` |

**코드 규칙**:
```kotlin
// Entity: data class, 불변성 유지
data class ChargingSession(
    val id: String,
    val chargerId: String,
    val startTime: Instant,
    val endTime: Instant?,
    val energyDelivered: Double,  // kWh
    val status: ChargingStatus
)

// UseCase: 단일 책임, invoke operator 사용
interface StartChargingUseCase {
    suspend operator fun invoke(
        chargerId: String,
        connectorId: String,
        userId: String
    ): Result<ChargingSession>
}

// Repository Interface: Domain에 정의, Data에서 구현
interface ChargerRepository {
    fun getChargerStatus(chargerId: String): Flow<ChargerStatus>
    suspend fun startCharging(request: StartChargingRequest): Result<ChargingSession>
    suspend fun stopCharging(sessionId: String): Result<ChargingSession>
}
```

---

### 3.2 Data Layer (데이터 관리)

**위치**: `data/`

**책임**:
- Repository 구현
- 외부 데이터 소스 관리
- DTO ↔ Entity 변환

**구성요소**:

| 구성요소 | 설명 | 예시 |
|----------|------|------|
| Repository Impl | Repository 인터페이스 구현체 | `ChargerRepositoryImpl` |
| DataSource | 실제 데이터 접근 | `RemoteDataSource`, `LocalDataSource` |
| DTO | 데이터 전송 객체 | `ChargerDto`, `ChargingSessionDto` |
| Mapper | DTO ↔ Entity 변환 | `ChargerMapper` |

**코드 규칙**:
```kotlin
// DTO: API/DB 스키마와 매핑
@Serializable
data class ChargerDto(
    @SerialName("charger_id") val chargerId: String,
    @SerialName("status_code") val statusCode: Int,
    @SerialName("connectors") val connectors: List<ConnectorDto>
)

// Mapper: 확장 함수로 구현
fun ChargerDto.toEntity(): Charger = Charger(
    id = chargerId,
    status = ChargerStatus.fromCode(statusCode),
    connectors = connectors.map { it.toEntity() }
)

fun Charger.toDto(): ChargerDto = ChargerDto(
    chargerId = id,
    statusCode = status.code,
    connectors = connectors.map { it.toDto() }
)

// Repository Implementation
class ChargerRepositoryImpl(
    private val remoteDataSource: ChargerRemoteDataSource,
    private val localDataSource: ChargerLocalDataSource
) : ChargerRepository {
    
    override fun getChargerStatus(chargerId: String): Flow<ChargerStatus> =
        remoteDataSource.observeChargerStatus(chargerId)
            .map { it.toEntity().status }
            .catch { emit(ChargerStatus.UNKNOWN) }
}

// DataSource Interface (Data Layer 내부)
interface ChargerRemoteDataSource {
    fun observeChargerStatus(chargerId: String): Flow<ChargerDto>
    suspend fun startCharging(request: StartChargingRequestDto): ChargerDto
}
```

---

### 3.3 Presentation Layer (UI)

**위치**: `presentation/`

**책임**:
- UI 렌더링 (Jetpack Compose)
- 사용자 인터랙션 처리
- UI 상태 관리

**구성요소**:

| 구성요소 | 설명 | 예시 |
|----------|------|------|
| Screen | Composable 화면 | `IdleScreen`, `ChargingScreen` |
| ViewModel | UI 로직, 상태 관리 | `ChargingViewModel` |
| UiState | 화면 상태 모델 | `ChargingUiState` |
| UiEvent | 사용자 액션 | `ChargingEvent.StartCharging` |
| Navigation | 화면 전환 | `NavGraph`, `Route` |

**코드 규칙**:
```kotlin
// UiState: sealed interface로 상태 모델링
sealed interface ChargingUiState {
    data object Loading : ChargingUiState
    data class Charging(
        val session: ChargingSession,
        val elapsedTime: Duration,
        val estimatedCost: Money
    ) : ChargingUiState
    data class Error(val message: String) : ChargingUiState
}

// UiEvent: 사용자 액션
sealed interface ChargingEvent {
    data class StartCharging(val connectorId: String) : ChargingEvent
    data object StopCharging : ChargingEvent
    data object NavigateBack : ChargingEvent
}

// ViewModel: UseCase 호출, 상태 관리
@HiltViewModel
class ChargingViewModel @Inject constructor(
    private val startChargingUseCase: StartChargingUseCase,
    private val stopChargingUseCase: StopChargingUseCase,
    private val getChargingStatusUseCase: GetChargingStatusUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<ChargingUiState>(ChargingUiState.Loading)
    val uiState: StateFlow<ChargingUiState> = _uiState.asStateFlow()
    
    fun onEvent(event: ChargingEvent) {
        when (event) {
            is ChargingEvent.StartCharging -> startCharging(event.connectorId)
            is ChargingEvent.StopCharging -> stopCharging()
            is ChargingEvent.NavigateBack -> { /* navigation */ }
        }
    }
}

// Screen: Stateless Composable
@Composable
fun ChargingScreen(
    uiState: ChargingUiState,
    onEvent: (ChargingEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        is ChargingUiState.Loading -> LoadingIndicator()
        is ChargingUiState.Charging -> ChargingContent(
            session = uiState.session,
            onStopClick = { onEvent(ChargingEvent.StopCharging) }
        )
        is ChargingUiState.Error -> ErrorContent(message = uiState.message)
    }
}
```

---

## 4. 패키지 구조

```
app/
├── src/main/kotlin/com/evcharger/kiosk/
│   ├── di/                          # Hilt DI 모듈
│   │   ├── AppModule.kt
│   │   ├── DataModule.kt
│   │   ├── DomainModule.kt
│   │   └── PresentationModule.kt
│   │
│   ├── domain/                      # Domain Layer
│   │   ├── model/                   # Entity
│   │   │   ├── Charger.kt
│   │   │   ├── ChargingSession.kt
│   │   │   ├── Connector.kt
│   │   │   ├── User.kt
│   │   │   └── Payment.kt
│   │   ├── repository/              # Repository Interface
│   │   │   ├── ChargerRepository.kt
│   │   │   ├── AuthRepository.kt
│   │   │   ├── PaymentRepository.kt
│   │   │   └── SettingsRepository.kt
│   │   ├── usecase/                 # UseCase Interface
│   │   │   ├── charging/
│   │   │   │   ├── StartChargingUseCase.kt
│   │   │   │   ├── StopChargingUseCase.kt
│   │   │   │   └── GetChargingStatusUseCase.kt
│   │   │   ├── auth/
│   │   │   │   ├── AuthenticateUserUseCase.kt
│   │   │   │   └── ValidateAdminUseCase.kt
│   │   │   └── payment/
│   │   │       └── ProcessPaymentUseCase.kt
│   │   └── exception/               # Domain Exception
│   │       ├── ChargingException.kt
│   │       └── AuthException.kt
│   │
│   ├── data/                        # Data Layer
│   │   ├── repository/              # Repository Implementation
│   │   │   ├── ChargerRepositoryImpl.kt
│   │   │   ├── AuthRepositoryImpl.kt
│   │   │   └── PaymentRepositoryImpl.kt
│   │   ├── datasource/              # DataSource
│   │   │   ├── remote/
│   │   │   │   ├── ChargerRemoteDataSource.kt
│   │   │   │   └── api/             # API Interface (Retrofit)
│   │   │   ├── local/
│   │   │   │   ├── ChargerLocalDataSource.kt
│   │   │   │   └── dao/             # Room DAO
│   │   │   └── mock/                # Mock Implementation
│   │   │       └── MockChargerDataSource.kt
│   │   ├── dto/                     # DTO
│   │   │   ├── ChargerDto.kt
│   │   │   └── ChargingSessionDto.kt
│   │   └── mapper/                  # DTO ↔ Entity Mapper
│   │       ├── ChargerMapper.kt
│   │       └── ChargingSessionMapper.kt
│   │
│   ├── presentation/                # Presentation Layer
│   │   ├── navigation/              # Navigation
│   │   │   ├── NavGraph.kt
│   │   │   └── Route.kt
│   │   ├── common/                  # 공통 UI 컴포넌트
│   │   │   ├── component/
│   │   │   │   ├── KioskButton.kt
│   │   │   │   ├── KioskCard.kt
│   │   │   │   └── StatusIndicator.kt
│   │   │   └── theme/
│   │   │       ├── Theme.kt
│   │   │       ├── Color.kt
│   │   │       └── Typography.kt
│   │   ├── user/                    # 사용자 화면
│   │   │   ├── idle/
│   │   │   │   ├── IdleScreen.kt
│   │   │   │   ├── IdleViewModel.kt
│   │   │   │   └── IdleUiState.kt
│   │   │   ├── auth/
│   │   │   ├── charging/
│   │   │   └── complete/
│   │   └── admin/                   # 관리자 화면
│   │       ├── login/
│   │       ├── dashboard/
│   │       └── settings/
│   │
│   └── KioskApplication.kt          # Application class
│
├── src/test/                        # Unit Test
└── src/androidTest/                 # Instrumentation Test
```

---

## 5. 의존성 규칙

### 5.1 레이어 간 의존성

```
┌──────────────────┐
│   Presentation   │ ──────────────────────────────────┐
└────────┬─────────┘                                   │
         │ depends on                                  │
         ▼                                             │
┌──────────────────┐                                   │
│     Domain       │ ◄─────────────────────────────────┤
└────────┬─────────┘                                   │
         │ defines interfaces                          │
         ▼                                             │
┌──────────────────┐                                   │
│      Data        │ implements interfaces             │
│                  │ ─────────────────────────────────►│
└──────────────────┘                                   
```

### 5.2 허용/금지 의존성

| From | To | 허용 |
|------|-----|------|
| Presentation | Domain | ✅ |
| Presentation | Data | ❌ (DI를 통해서만) |
| Domain | Presentation | ❌ |
| Domain | Data | ❌ |
| Data | Domain | ✅ (Repository 구현을 위해) |
| Data | Presentation | ❌ |

### 5.3 DI (Dependency Injection)

Hilt를 사용하여 의존성 주입:

```kotlin
// DataModule.kt
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    
    @Binds
    @Singleton
    abstract fun bindChargerRepository(
        impl: ChargerRepositoryImpl
    ): ChargerRepository
}

// DomainModule.kt
@Module
@InstallIn(ViewModelComponent::class)
object DomainModule {
    
    @Provides
    @ViewModelScoped
    fun provideStartChargingUseCase(
        chargerRepository: ChargerRepository,
        paymentRepository: PaymentRepository
    ): StartChargingUseCase = StartChargingUseCaseImpl(
        chargerRepository,
        paymentRepository
    )
}
```

---

## 6. 데이터 흐름

### 6.1 충전 시작 플로우

```
┌─────────┐    ┌───────────┐    ┌────────────────┐    ┌────────────────┐
│ Screen  │───►│ ViewModel │───►│    UseCase     │───►│   Repository   │
│ (Event) │    │           │    │                │    │                │
└─────────┘    └───────────┘    └────────────────┘    └────────────────┘
                    │                   │                      │
                    │                   │                      ▼
                    │                   │              ┌────────────────┐
                    │                   │              │   DataSource   │
                    │                   │              │  (Remote/Mock) │
                    │                   │              └────────────────┘
                    │                   │                      │
                    │                   │◄─────────────────────┘
                    │                   │     Result<Session>
                    │◄──────────────────┘
                    │        UiState
                    ▼
             ┌─────────────┐
             │   Screen    │
             │ (Recompose) │
             └─────────────┘
```

### 6.2 실시간 충전 상태 (Flow)

```kotlin
// Repository
fun getChargingStatus(sessionId: String): Flow<ChargingStatus>

// ViewModel
val chargingStatus = getChargingStatusUseCase(sessionId)
    .map { status -> ChargingUiState.Charging(status) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initial)

// Screen
val uiState by viewModel.chargingStatus.collectAsStateWithLifecycle()
```

---

## 7. 에러 처리

### 7.1 Result 타입 사용

```kotlin
// Domain Layer에서 Result 사용
suspend fun startCharging(request: Request): Result<ChargingSession>

// UseCase 구현
class StartChargingUseCaseImpl(...) : StartChargingUseCase {
    override suspend fun invoke(...): Result<ChargingSession> = runCatching {
        // validation
        if (!validator.isValid(request)) {
            throw ChargingException.InvalidRequest("Invalid request")
        }
        // execute
        repository.startCharging(request).getOrThrow()
    }
}

// ViewModel에서 처리
viewModelScope.launch {
    startChargingUseCase(request)
        .onSuccess { session -> _uiState.value = UiState.Success(session) }
        .onFailure { error -> _uiState.value = UiState.Error(error.message) }
}
```

### 7.2 도메인 예외 계층

```kotlin
sealed class ChargingException(message: String) : Exception(message) {
    class InvalidRequest(message: String) : ChargingException(message)
    class ConnectorBusy(message: String) : ChargingException(message)
    class PaymentFailed(message: String) : ChargingException(message)
    class HardwareError(message: String) : ChargingException(message)
}
```

---

## 8. 테스트 전략

### 8.1 레이어별 테스트

| Layer | 테스트 유형 | 도구 |
|-------|-------------|------|
| Domain | Unit Test | JUnit5, Mockk |
| Data | Unit Test + Integration | JUnit5, MockWebServer |
| Presentation | UI Test | Compose Testing, Turbine |

### 8.2 테스트 더블

```kotlin
// Fake Repository for Testing
class FakeChargerRepository : ChargerRepository {
    private val chargers = mutableMapOf<String, Charger>()
    
    override suspend fun getCharger(id: String): Result<Charger> =
        chargers[id]?.let { Result.success(it) }
            ?: Result.failure(NotFoundException("Charger not found"))
    
    // Test helper
    fun addCharger(charger: Charger) {
        chargers[charger.id] = charger
    }
}
```

---

## 9. 확장 포인트

통신 기능 구현 시 다음 인터페이스를 구현하면 됩니다:

### 9.1 DataSource 구현

```kotlin
// Remote API 연동
class ChargerRemoteDataSourceImpl(
    private val api: ChargerApi,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ChargerRemoteDataSource {
    
    override fun observeChargerStatus(chargerId: String): Flow<ChargerDto> =
        flow {
            while (true) {
                emit(api.getChargerStatus(chargerId))
                delay(1000) // polling interval
            }
        }.flowOn(dispatcher)
}
```

### 9.2 하드웨어 연동

```kotlin
// 하드웨어 제어 인터페이스 (Domain에 정의)
interface ChargerHardwareController {
    suspend fun enableConnector(connectorId: String): Result<Unit>
    suspend fun disableConnector(connectorId: String): Result<Unit>
    fun observeMeterValue(connectorId: String): Flow<MeterValue>
}

// 실제 구현 (Data Layer)
class OcppChargerHardwareController(...) : ChargerHardwareController {
    // OCPP 프로토콜 구현
}
```

---

## 부록: 체크리스트

### 새 기능 추가 시

- [ ] Entity가 필요한가? → `domain/model/`
- [ ] 새 UseCase가 필요한가? → `domain/usecase/`
- [ ] Repository 메서드 추가가 필요한가? → `domain/repository/` (interface)
- [ ] DTO가 필요한가? → `data/dto/`
- [ ] DataSource 메서드가 필요한가? → `data/datasource/`
- [ ] Mapper가 필요한가? → `data/mapper/`
- [ ] 새 화면이 필요한가? → `presentation/{user|admin}/`
- [ ] Navigation 경로 추가가 필요한가? → `presentation/navigation/`

### 코드 리뷰 시

- [ ] Domain Layer에 외부 의존성이 없는가?
- [ ] UseCase가 단일 책임을 가지는가?
- [ ] DTO와 Entity가 분리되어 있는가?
- [ ] UI가 Stateless Composable인가?
- [ ] 에러 처리가 Result 타입으로 되어 있는가?
