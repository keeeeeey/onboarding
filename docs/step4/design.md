# 단계 4 설계 — Spring Boot로 재작성

> 작성일: ✍️ · 상태: 초안

## 1. 목표

단계 1~3에서 만든 애플리케이션과 **같은 기능, 같은 경로, 같은 응답**을 Spring Boot로 다시 만든다. 그리고 직접 만든 각 부분이 Spring의 어디에 해당하는지 소스를 따라가며 확인한다.

## 2. 요구사항

### 기능

- [ ] 공통 도메인의 모든 기능이 같은 경로와 같은 상태 코드로 동작한다
- [ ] 단계 1~3의 시나리오 테스트를 Spring 버전에서도 통과시킨다
- [ ] 입력 검증(`@Valid`)과 공통 예외 처리(`@RestControllerAdvice` 또는 `@ControllerAdvice`)
- [ ] 세션 기반 로그인과 로그인 필수 경로 검사(인터셉터)

### 비교 산출물

- [ ] 직접 만든 구성 요소 ↔ Spring 구성 요소 대응표 (소스 위치 포함)
- [ ] 코드량, 설정 방식, 테스트 방식 비교
- [ ] 디버거로 요청 하나를 따라간 기록 (`DispatcherServlet.doDispatch`부터 컨트롤러까지)

## 3. 프로젝트 구성

| 항목 | 값 |
| --- | --- |
| 생성 | IntelliJ 새 프로젝트 → Spring Boot (또는 start.spring.io) |
| Java | 21 |
| 빌드 | Gradle (Kotlin DSL) |
| 의존성 | Spring Web, Validation, ✍️ 화면이 필요하면 Thymeleaf |
| 위치 | ✍️ 같은 저장소의 별도 모듈 또는 별도 폴더 (`step4/`) |

```
onboarding
├── OnboardingApplication     @SpringBootApplication
├── user
│   ├── User, UserRepository, MemoryUserRepository   단계 3에서 거의 그대로 가져옴
│   ├── UserService
│   ├── UserController, LoginController
│   └── dto (SignUpRequest, LoginRequest)
├── article
│   └── (같은 구조)
└── common
    ├── LoginCheckInterceptor
    ├── WebConfig              인터셉터 등록 (WebMvcConfigurer)
    └── GlobalExceptionHandler
```

## 4. 요청 처리 흐름 (Spring)

```mermaid
sequenceDiagram
    participant T as Tomcat (NIO Connector)
    participant F as Filter 체인
    participant D as DispatcherServlet
    participant M as RequestMappingHandlerMapping
    participant I as HandlerInterceptor
    participant A as RequestMappingHandlerAdapter
    participant C as Controller
    participant V as View / HttpMessageConverter
    T->>F: HttpServletRequest
    F->>D: service()
    D->>M: getHandler()
    M-->>D: HandlerExecutionChain (HandlerMethod + 인터셉터)
    D->>I: preHandle (로그인 검사)
    D->>A: handle()
    A->>C: ArgumentResolver로 인자 준비 후 호출
    C-->>A: 반환값
    A-->>D: ModelAndView 또는 바디 직접 작성
    D->>V: render / write
    D->>I: postHandle, afterCompletion
```

## 5. 핵심 설계 결정

| 결정 | 선택 | 이유 | 검토한 대안 |
| --- | --- | --- | --- |
| 도메인 코드 | 단계 3의 `User`, `Article`, 서비스, 리포지토리를 최대한 그대로 가져옴 | 프레임워크에 의존하지 않게 만들어 둔 효과를 확인 | 처음부터 새로 작성 |
| 저장소 | 메모리 리포지토리 유지 | 비교 대상을 맞추기 위해. DB는 범위 밖 | Spring Data JPA + H2 |
| 응답 형식 | ✍️ 단계 2와 같게 (HTML이면 Thymeleaf, JSON이면 `@RestController`) | 같은 결과를 내야 비교가 의미 있음 | |
| 로그인 검사 | `HandlerInterceptor` | 단계 2의 인터셉터와 1:1로 비교 가능 | 서블릿 필터, Spring Security |
| 예외 처리 | `@ControllerAdvice` + `@ExceptionHandler` | 단계 1·2의 "예외 → 상태 코드" 한곳 처리와 대응 | 컨트롤러마다 `try-catch` |
| 스레드 | 기본 Tomcat 스레드풀, 비교용으로 `spring.threads.virtual.enabled=true`도 시험 | 단계 1의 가상 스레드 선택과 비교 | |
| 테스트 | `@WebMvcTest`(컨트롤러), `@SpringBootTest` + `TestRestTemplate`(시나리오) | 단계 1~3의 테스트와 같은 시나리오를 재사용 | MockMvc만 사용 |

## 6. 비교 방법

1. 같은 시나리오(회원가입 → 로그인 → 글쓰기 → 로그아웃)를 두 서버에 보내고 응답(상태 코드, 헤더, 바디)을 비교한다.
2. `DispatcherServlet.doDispatch`, `DefaultListableBeanFactory.preInstantiateSingletons`에 브레이크포인트를 걸고 따라가며 대응표를 검증한다.
3. ✍️ (선택) 간단한 부하 테스트로 처리량을 비교한다 (`wrk`, `ab` 등).

## 7. 일정

| 기간 | 할 일 |
| --- | --- |
| 1~2일차 | 이 문서 확정, 프로젝트 생성, 대응표 초안 |
| 3~6일차 | 도메인 이전, 컨트롤러, 검증, 예외 처리, 인터셉터 |
| 7~9일차 | 테스트, 시나리오 비교 |
| 10~12일차 | 디버거로 소스 따라가기, 대응표 검증 |
| 13~14일차 | README와 전체 회고, `step4` 태그 |

단계 4는 구현량이 적은 대신 **비교와 정리에 시간을 더 쓴다.**

## 8. 열린 질문

- [ ] "같은 애플리케이션"의 범위 (화면 포함 여부, DB 사용 여부)
- [ ] Spring Security 사용이 허용되는지, 오히려 쓰지 말아야 하는지

## 변경 이력

| 날짜 | 내용 |
| --- | --- |
| ✍️ | 초안 작성 |
