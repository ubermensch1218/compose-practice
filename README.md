# EV Charger Kiosk

전기차(EV) 완속충전기 키오스크용 Android 애플리케이션

## Tech Stack

| Category | Technology |
|----------|------------|
| Language | Kotlin 2.1 |
| UI | Jetpack Compose (BOM 2024.12) |
| Design | Material 3 |
| Architecture | Clean Architecture + MVVM |
| DI | Hilt |
| Async | Coroutines + Flow |
| Navigation | Compose Navigation (Type-Safe) |

## Project Structure

```
app/src/main/kotlin/com/evcharger/kiosk/
├── di/                     # Hilt DI modules
├── domain/                 # Domain Layer (Pure Kotlin)
│   ├── model/             # Entities
│   ├── repository/        # Repository interfaces
│   └── usecase/           # UseCase interfaces
├── data/                   # Data Layer
│   ├── dto/               # Data Transfer Objects
│   ├── mapper/            # DTO <-> Entity mappers
│   ├── repository/        # Repository implementations
│   └── datasource/mock/   # Mock data sources (demo)
└── presentation/           # Presentation Layer
    ├── navigation/        # Navigation graph & routes
    ├── common/            # Shared components & theme
    ├── user/              # User screens
    └── admin/             # Admin screens
```

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│                   Presentation Layer                     │
│  ┌─────────┐  ┌───────────┐  ┌───────────────────────┐  │
│  │ Compose │  │ ViewModel │  │ UiState (StateFlow)   │  │
│  └─────────┘  └───────────┘  └───────────────────────┘  │
├─────────────────────────────────────────────────────────┤
│                     Domain Layer                         │
│  ┌─────────┐  ┌───────────┐  ┌───────────────────────┐  │
│  │ Entity  │  │  UseCase  │  │ Repository Interface  │  │
│  └─────────┘  └───────────┘  └───────────────────────┘  │
├─────────────────────────────────────────────────────────┤
│                      Data Layer                          │
│  ┌─────────┐  ┌───────────┐  ┌───────────────────────┐  │
│  │   DTO   │  │  Mapper   │  │ Repository Impl       │  │
│  └─────────┘  └───────────┘  └───────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

## Features

### User Mode (14 screens)
- Idle (standby) screen
- Authentication (Card / QR / Guest)
- Connector selection
- Charge option (Amount / Duration / Full)
- Payment confirmation
- Real-time charging status
- Charge completion & receipt

### Admin Mode (6 screens)
- Admin login (PIN)
- Dashboard (status overview)
- Charger control
- System logs
- Settings
- Settlement reports

## Documentation

| Document | Description |
|----------|-------------|
| [01_PRD.md](docs/01_PRD.md) | Product Requirements |
| [02_ARCHITECTURE.md](docs/02_ARCHITECTURE.md) | Architecture Design |
| [03_SCREEN_SPEC.md](docs/03_SCREEN_SPEC.md) | Screen Specifications |
| [04_INTERFACE_SPEC.md](docs/04_INTERFACE_SPEC.md) | Interface Design |

## Quick Start

```bash
# Clone
git clone https://github.com/ubermensch1218/compose-practice.git
cd compose-practice/Kiosk/project1

# Build
./gradlew assembleDebug

# Install
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Requirements

- Android Studio Ladybug (2024.2.1) or later
- JDK 17
- Android SDK 35 (target), 26 (min)

## Integration Guide

This project provides **interfaces only** for external systems. Implement the following:

### Repository Interfaces (domain/repository/)
- `ChargerRepository` - Charger status & control
- `ChargingRepository` - Session management
- `AuthRepository` - User authentication
- `PaymentRepository` - Payment processing

### DataSource Interfaces (data/datasource/)
- Implement `Remote` or `Hardware` data sources
- Replace mock implementations in DI module

### Example: Replacing Mock with Real API

```kotlin
// di/DataModule.kt
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    @Singleton
    abstract fun bindChargerRepository(
        // Change from: MockChargerRepository
        impl: RealChargerRepositoryImpl
    ): ChargerRepository
}
```

## License

Proprietary - For demonstration purposes only
