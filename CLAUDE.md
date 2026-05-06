# Project: OnKyeo

## Overview
혼자서는 오래 못 가는 학습자가 그룹원과 함께 화면을 켜고 버티며 AI로 성장을 확인할 수 있는 온라인 학습 공간

## Tech Stack
- Language: Java 21
- Framework: Spring Boot 3.5.7, Gradle, Spring Security + JWT
- Database: PostgreSQL (pgvector 확장 포함)
- Cache: Redis
- Message Broker: Apache Kafka
- AI: Claude/GPT API, pgvector
- Real-time Engine: LiveKit SDK, FCM, SSE (Server-Sent Events)
- Frontend: Flutter, Riverpod
- Infrastructure: AWS, Docker, GitHub Actions

---

## Architecture: Hexagonal (Ports & Adapters)

외부 의존성이 도메인을 침범하지 않도록 포트와 어댑터로 경계를 분리합니다.

```
[Driving Side]          [Application Core]           [Driven Side]
REST / SSE / Kafka  →   Port(Inbound)                Port(Outbound)   →  JPA / Redis / Kafka / AI
(Inbound Adapter)       UseCase Interface            Repository Port      (Outbound Adapter)
                        ↓
                        Service / Facade
                        ↓
                        Domain (Entity, Value Object)
```

- **Domain**: 순수 비즈니스 규칙. 외부 프레임워크 의존 없음.
- **Application/Port/Inbound**: UseCase 인터페이스 (Driving Port)
- **Application/Port/Outbound**: Repository 인터페이스 (Driven Port)
- **Application/Service, Facade**: 인바운드 포트 구현체. 아웃바운드 포트를 주입받아 사용.
- **Adapter/Inbound**: Controller, SSE, Kafka Consumer — 유즈케이스를 호출하는 드라이빙 어댑터
- **Adapter/Outbound**: JPA, Redis, Kafka Producer, AI API — 아웃바운드 포트를 구현하는 드리븐 어댑터
- **Infrastructure**: Security Filter, Config 빈, Scheduler 등 횡단 관심사

---

## Project Structure

```
backend/
├── src/main/java/com/onkyeo/
│   ├── adapter/
│   │   ├── inbound/
│   │   │   ├── web/          # REST Controller (드라이빙 어댑터)
│   │   │   ├── sse/          # SSE Handler (드라이빙 어댑터)
│   │   │   └── kafka/        # Kafka Consumer (드라이빙 어댑터)
│   │   └── outbound/
│   │       ├── jpa/          # JPA Repository 구현체 (드리븐 어댑터)
│   │       ├── redis/        # Redis 구현체 (드리븐 어댑터)
│   │       ├── kafka/        # Kafka Producer (드리븐 어댑터)
│   │       ├── livekit/      # LiveKit 연동 (드리븐 어댑터)
│   │       └── ai/           # Claude/GPT API 연동 (드리븐 어댑터)
│   ├── application/
│   │   ├── facade/           # Facade — 유스케이스 조합 (인바운드 포트 구현)
│   │   ├── service/          # Service — 단순 유스케이스 (인바운드 포트 구현)
│   │   └── port/
│   │       ├── inbound/      # UseCase 인터페이스 (드라이빙 포트)
│   │       └── outbound/     # RepositoryPort 인터페이스 (드리븐 포트)
│   ├── domain/               # 엔티티, 값 객체, 도메인 규칙 (외부 의존 없음)
│   └── infrastructure/
│       ├── config/           # Security, Redis, JPA, Kafka 설정
│       ├── security/         # JWT Filter, UserDetailsService
│       └── batch/            # Spring Scheduler
├── src/main/resources/
│   ├── application.yml
│   └── application-local.yml
└── build.gradle
```

```
frontend/
├── lib/
│   ├── core/
│   │   ├── constants/        # API URL, 상수
│   │   ├── network/          # Dio 설정, 인터셉터
│   │   └── theme/            # 앱 테마, 색상
│   ├── data/
│   │   ├── datasource/       # API 호출
│   │   └── repository/       # Repository 구현체
│   ├── domain/
│   │   ├── model/            # 데이터 모델
│   │   └── repository/       # Repository 인터페이스
│   ├── presentation/
│   │   ├── screen/
│   │   │   ├── home/
│   │   │   ├── study/
│   │   │   ├── ranking/
│   │   │   ├── reflection/
│   │   │   └── report/
│   │   ├── widget/           # 공통 위젯
│   │   └── provider/         # Riverpod Provider
│   └── main.dart
├── pubspec.yaml
└── .env
```

### 서비스 목록

| 서비스          | 역할                                         |
|:-------------|:-------------------------------------------|
| `user`       | **회원**: 회원가입 및 로그인, JWT 인증 및 인가 처리         |
| `group`      | **그룹**: 그룹 생성 및 가입, 그룹 관리 및 멤버 강퇴          |
| `study`      | **학습**: 공부 시작 및 종료 처리, 학습 타임라인 및 기록 관리     |
| `reflection` | **회고**: 회고 작성 및 공개 설정, 회고 좋아요(하트) 기능       |
| `report`     | **리포트**: AI 주간 학습 리포트 생성, 주간 및 일일 학습 목표 설정 |
| `ranking`    | **랭킹**: 일일 그룹 내 학습 시간 및 점수 랭킹 산정           |

---

## Code Style Rules

- 모든 엔티티는 `BaseEntity`를 상속해야 합니다. `BaseEntity`는 생성/수정/삭제 시각과 생성자/수정자/삭제자를 JPA Auditing으로 자동 관리합니다. 삭제는 물리 삭제가 아닌 소프트 딜리트를 사용하며, `BaseEntity`의 `delete(userId)` 메서드를 호출합니다. 삭제 여부는 `isDeleted()`로 확인합니다.
- 엔티티 생성자는 `private` 또는 `protected`로 막고, 외부에서는 반드시 정적 팩토리 메서드인 `create(...)` 를 통해 생성합니다. 팩토리 메서드 안에서 유효성 검증 로직을 함께 처리합니다.
- Lombok은 `@Getter`와 `@NoArgsConstructor(access = AccessLevel.PROTECTED)` 조합으로 사용합니다. 테이블명은 서비스 접두사를 붙인 복수형으로 짓습니다(예: `ok_users`, `ok_study_sessions`). 모든 컬럼에는 `@Comment`로 한국어 설명을 달아야 합니다.
- 커맨드 객체와 응답 DTO는 Java `record`로 작성합니다. 요청 DTO에서 커맨드로의 변환은 DTO 안에 `toCommand()` 메서드를 두어 처리합니다. Controller는 DTO만 알고, Service/Facade는 Command만 받도록 계층을 구분합니다.
- 클래스에 `@Slf4j`를 선언하고 `log.info / warn / error`를 사용합니다. 생성·실패·완료 등 중요 이벤트 로그에는 `userId`, `groupId`, `studyId` 같은 주요 식별자를 반드시 포함합니다. 예외 스택 트레이스는 `log.error("메시지", e)` 형태로 예외 객체를 마지막 인자로 전달합니다.
- 의존성 방향: `Adapter → Application(Port) → Domain`. Domain은 Application/Adapter를 절대 참조하지 않습니다. Outbound 어댑터는 반드시 Outbound Port 인터페이스를 구현합니다.

---

## Commands

### Backend
```bash
./gradlew build          # 빌드
./gradlew bootRun        # 로컬 실행
./gradlew test           # 전체 테스트
./gradlew test --tests "com.onkyeo.SomeTest"  # 단일 테스트
```

### Frontend
```bash
flutter run              # 개발 실행
flutter build apk        # Android 빌드
flutter test             # 테스트
```

### Docker
```bash
docker-compose up -d     # 인프라 실행 (PostgreSQL, Redis, Kafka)
docker-compose down      # 종료
docker-compose logs -f [service]  # 로그 확인
```