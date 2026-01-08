# PRD: EV 완속충전기 키오스크 애플리케이션

## 1. 개요

### 1.1 프로젝트 정보
| 항목 | 내용 |
|------|------|
| 프로젝트명 | EV Charger Kiosk |
| 플랫폼 | Android (Kiosk Mode) |
| 개발 언어 | Kotlin |
| UI Framework | Jetpack Compose |
| Design System | Material 3 |
| Architecture | Clean Architecture |

### 1.2 프로젝트 목적
전기차(EV) 완속충전기에 탑재되는 키오스크용 Android 애플리케이션 개발.
사용자가 직관적으로 충전을 시작/종료하고, 관리자가 충전기를 효율적으로 관리할 수 있는 UI/UX 제공.

### 1.3 주요 고려사항
- **실외 환경**: 직사광선 하에서도 가독성 확보 (고대비, 큰 폰트)
- **터치 인터페이스**: 장갑 착용 상태에서도 조작 가능한 큰 터치 영역
- **다국어 지원**: 한국어, 영어 기본 지원
- **접근성**: 시각장애인을 위한 음성 안내 고려
- **안정성**: 24/7 무인 운영 환경에서의 안정적 동작

---

## 2. 사용자 정의

### 2.1 Primary User: 충전 사용자
- 전기차 소유자
- 다양한 연령대 (20~70대)
- 기술 숙련도: 다양함 (스마트폰 사용 수준)

### 2.2 Secondary User: 현장 관리자
- 충전소 관리 인력
- 기본적인 기기 조작 능력 보유
- 장애 상황 1차 대응 담당

### 2.3 Tertiary User: 시스템 관리자
- 원격 모니터링 및 제어
- 통계 및 리포트 확인
- (본 프로젝트 범위 외 - 백오피스 시스템)

---

## 3. 기능 요구사항

### 3.1 사용자 기능 (User Mode)

#### 3.1.1 충전 시작 플로우
| 단계 | 화면 | 설명 |
|------|------|------|
| 1 | 대기 화면 | 충전기 상태 표시, "충전 시작" CTA |
| 2 | 인증 방식 선택 | 회원카드 / 신용카드 / QR코드 / 비회원 |
| 3 | 인증 처리 | 카드 태그 또는 QR 스캔 대기 |
| 4 | 커넥터 선택 | 복수 커넥터 시 선택 (AC3상, DC차데모 등) |
| 5 | 충전 옵션 선택 | 충전량/금액/시간 기반 선택 |
| 6 | 결제 확인 | 예상 금액 표시, 결제 진행 |
| 7 | 충전 시작 안내 | 커넥터 연결 안내 |
| 8 | 충전 중 | 실시간 충전 현황 표시 |

#### 3.1.2 충전 종료 플로우
| 단계 | 화면 | 설명 |
|------|------|------|
| 1 | 충전 중 화면 | "충전 종료" 버튼 |
| 2 | 종료 확인 | 충전 요약 정보 표시 |
| 3 | 결제 완료 | 최종 결제 금액, 영수증 옵션 |
| 4 | 완료 | 커넥터 분리 안내, 대기 화면 복귀 |

#### 3.1.3 부가 기능
- **충전 이력 조회**: 회원 인증 후 최근 충전 이력 확인
- **요금 안내**: 시간대별/충전 타입별 요금표 표시
- **고객센터 연결**: 긴급 연락처, QR 기반 채팅 연결
- **충전소 정보**: 위치, 운영시간, 주변 편의시설

### 3.2 관리자 기능 (Admin Mode)

#### 3.2.1 진입 방식
- 물리 키 + 비밀번호 2단계 인증
- 또는 관리자 카드 태그

#### 3.2.2 관리 기능
| 기능 | 설명 |
|------|------|
| 충전기 상태 조회 | 각 커넥터별 상태, 오류 코드 |
| 수동 제어 | 강제 충전 시작/종료, 리셋 |
| 로그 조회 | 최근 충전/오류/이벤트 로그 |
| 설정 변경 | 화면 밝기, 볼륨, 네트워크 |
| 테스트 모드 | 각 컴포넌트 동작 테스트 |
| 정산 조회 | 일별/월별 충전량, 매출 요약 |

---

## 4. 화면 목록 (약 20P)

### 4.1 사용자 화면 (14P)
| # | 화면명 | 화면 ID | 설명 |
|---|--------|---------|------|
| 1 | 대기 화면 | `idle` | 충전기 상태, 광고/안내 영역 |
| 2 | 인증 방식 선택 | `auth_select` | 4가지 인증 방식 선택 |
| 3 | 카드 인증 | `auth_card` | 카드 태그 대기 |
| 4 | QR 인증 | `auth_qr` | QR 스캔 대기 |
| 5 | 비회원 인증 | `auth_guest` | 휴대폰 번호 입력 |
| 6 | 커넥터 선택 | `connector_select` | 사용 가능 커넥터 표시 |
| 7 | 충전 옵션 선택 | `charge_option` | 충전량/금액/완충 선택 |
| 8 | 결제 확인 | `payment_confirm` | 예상 금액, 결제 진행 |
| 9 | 충전 시작 안내 | `charge_guide` | 커넥터 연결 애니메이션 |
| 10 | 충전 중 | `charging` | 실시간 현황, 남은 시간 |
| 11 | 충전 완료 | `charge_complete` | 결제 완료, 영수증 |
| 12 | 충전 이력 | `history` | 최근 충전 목록 |
| 13 | 요금 안내 | `pricing` | 요금표 |
| 14 | 고객센터 | `support` | 연락처, FAQ |

### 4.2 관리자 화면 (6P)
| # | 화면명 | 화면 ID | 설명 |
|---|--------|---------|------|
| 15 | 관리자 로그인 | `admin_login` | 비밀번호 입력 |
| 16 | 관리자 대시보드 | `admin_dashboard` | 상태 요약, 메뉴 |
| 17 | 충전기 제어 | `admin_control` | 수동 제어 패널 |
| 18 | 로그 조회 | `admin_logs` | 이벤트 로그 목록 |
| 19 | 설정 | `admin_settings` | 시스템 설정 |
| 20 | 정산 조회 | `admin_settlement` | 매출/충전량 통계 |

---

## 5. 비기능 요구사항

### 5.1 성능
- 화면 전환: 300ms 이내
- 터치 반응: 100ms 이내
- 앱 시작: 5초 이내 (Cold Start)

### 5.2 안정성
- 24/7 무중단 운영
- 메모리 릭 없는 장시간 운영
- 네트워크 단절 시 오프라인 모드 지원

### 5.3 보안
- 관리자 모드 2단계 인증
- 민감 정보 암호화 저장
- 통신 데이터 암호화 (TLS 1.3)

### 5.4 유지보수성
- Clean Architecture 기반 모듈화
- 단위 테스트 커버리지 80% 이상
- 문서화된 API 인터페이스

---

## 6. 기술 스택

### 6.1 필수 스택
| 분류 | 기술 |
|------|------|
| Language | Kotlin 1.9+ |
| UI | Jetpack Compose (BOM 2024.x) |
| Design | Material 3 |
| Architecture | Clean Architecture + MVVM |
| DI | Hilt |
| Async | Kotlin Coroutines + Flow |
| Navigation | Compose Navigation |

### 6.2 권장 스택
| 분류 | 기술 |
|------|------|
| Network | Retrofit + OkHttp (인터페이스만) |
| Local DB | Room (인터페이스만) |
| Image | Coil |
| Testing | JUnit5, Mockk, Turbine |

---

## 7. 프로젝트 범위

### 7.1 In Scope (본 프로젝트 범위)
- UI/UX 디자인 및 Compose 구현
- Clean Architecture 구조 설계 및 구현
- Domain Layer (Entity, UseCase Interface)
- Data Layer (Repository Interface, DTO)
- Presentation Layer (ViewModel, UI State, Compose UI)
- Mock/Fake 구현체를 통한 데모 동작

### 7.2 Out of Scope (통신 기능 - 자사 구현)
- 실제 API 통신 구현
- 하드웨어 제어 연동 (충전기, 카드리더, 프린터)
- 결제 모듈 연동
- 백오피스 시스템

---

## 8. 마일스톤

| Phase | 내용 | 산출물 |
|-------|------|--------|
| 1 | 문서화 | PRD, Architecture Doc, Screen Spec, Interface Spec |
| 2 | 프로젝트 셋업 | Android 프로젝트, 패키지 구조, DI 설정 |
| 3 | Domain Layer | Entity, UseCase Interface |
| 4 | Data Layer | Repository Interface, DTO, Fake Implementation |
| 5 | Presentation | ViewModel, UI State, Navigation |
| 6 | UI 구현 | 전체 화면 Compose 구현 |
| 7 | 테스트 & 문서화 | 단위 테스트, README |

---

## 부록 A: 용어 정의

| 용어 | 정의 |
|------|------|
| 완속충전기 | AC 7~22kW급 충전기 (충전 시간 4~8시간) |
| 커넥터 | 충전 케이블 연결 단자 (AC3상, DC차데모, DC콤보 등) |
| OCPP | Open Charge Point Protocol, 충전기 통신 표준 |
| SOC | State of Charge, 배터리 충전 상태 (%) |

## 부록 B: 참고 자료

- Material Design 3: https://m3.material.io/
- Jetpack Compose: https://developer.android.com/jetpack/compose
- Clean Architecture: https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html
