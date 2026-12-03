# 단계 4 — Spring Boot로 재작성

단계 1~3에서 직접 만든 애플리케이션을 Spring Boot로 다시 만들었습니다. 기능과 경로, 응답은 같습니다. 이 문서는 **직접 만든 것과 Spring이 무엇이 같고 무엇이 다른지**를 정리합니다.

## 실행

```bash
./gradlew bootRun        # http://localhost:8080
./gradlew test
```

## 한눈에 보는 대응표

| 계층 | 직접 만든 것 (단계) | Spring Boot | 소스 위치 |
| --- | --- | --- | --- |
| 서버 | `HttpServer` + 가상 스레드 (1) | 내장 Tomcat, NIO Connector, 스레드풀 | `TomcatWebServer`, `NioEndpoint` |
| 요청 파싱 | `HttpRequestParser` (1) | Tomcat HTTP 파서 | `Http11InputBuffer` |
| 요청/응답 객체 | `HttpRequest`, `HttpResponse` (1) | `HttpServletRequest`, `HttpServletResponse` | `org.apache.catalina.connector.Request` |
| 세션 | `SessionManager` (1) | `HttpSession`, `JSESSIONID` | `StandardManager` |
| 프론트 컨트롤러 | `DispatcherServlet` (2) | `DispatcherServlet` | `DispatcherServlet.doDispatch` |
| 핸들러 매핑 | `AnnotationHandlerMapping` (2) | `RequestMappingHandlerMapping` | `AbstractHandlerMethodMapping` |
| 핸들러 실행 | `HandlerAdapter` (2) | `RequestMappingHandlerAdapter` | `InvocableHandlerMethod.invokeForRequest` |
| 인자 바인딩 | `ArgumentResolver` (2) | `HandlerMethodArgumentResolver` | `HandlerMethodArgumentResolverComposite` |
| 뷰 / JSON | `ViewResolver`, `JsonView` (2) | `ViewResolver`, `HttpMessageConverter` | `MappingJackson2HttpMessageConverter` |
| 로그인 검사 | 인터셉터 (2) | `HandlerInterceptor` | `HandlerExecutionChain.applyPreHandle` |
| 예외 처리 | `ConnectionHandler`의 변환 (1·2) | `@ControllerAdvice`, `BasicErrorController` | `ExceptionHandlerExceptionResolver` |
| 컴포넌트 스캔 | `BeanScanner` (3) | `@ComponentScan` | `ClassPathBeanDefinitionScanner` |
| 빈 생성·주입 | `BeanFactory` (3) | `DefaultListableBeanFactory` | `ConstructorResolver.autowireConstructor` |
| 순환 참조 | "생성 중" 스택 (3) | 같은 원리 | `DefaultSingletonBeanRegistry.singletonsCurrentlyInCreation` |
| 시작 | `Application.main` 에서 직접 조립 | `@SpringBootApplication` + 자동 설정 | `SpringApplication.run`, `@EnableAutoConfiguration` |

✍️ 디버거로 직접 따라가며 확인한 항목에 표시하고, 다르게 동작한 점을 아래에 추가

## 같았던 것

- 요청 처리의 큰 흐름: 프론트 컨트롤러 → 매핑 → 어댑터 → 인자 바인딩 → 실행 → 뷰
- 빈을 시작할 때 만들고, 생성자 주입으로 연결하고, "생성 중" 표시로 순환 참조를 잡는 방식
- 도메인 코드: ✍️ 단계 3에서 그대로 가져온 클래스 수와 바꾼 부분

## 달랐던 것

- **연결 처리:** Tomcat은 NIO로 대기 중인 연결이 스레드를 차지하지 않습니다. 직접 만든 서버는 연결 하나가 스레드 하나를 끝까지 씁니다.
- **빈 정의와 생성의 분리:** Spring은 `BeanDefinition`을 먼저 모으고, `BeanPostProcessor` 같은 확장 지점을 거쳐 빈을 만듭니다. AOP 프록시(`@Transactional`)가 여기서 만들어집니다.
- **자동 설정:** 직접 만든 버전은 `main`에서 모든 것을 조립했고, Spring Boot는 클래스패스에 있는 라이브러리를 보고 조건부로 설정합니다(`@ConditionalOnClass` 등).
- ✍️ 직접 확인한 차이 추가

## 비교 수치

| 항목 | 직접 만든 버전 | Spring Boot |
| --- | --- | --- |
| 프레임워크 코드 줄 수 | ✍️ | 0 (라이브러리) |
| 애플리케이션 코드 줄 수 | ✍️ | ✍️ |
| 시작 시간 | ✍️ | ✍️ |
| 테스트 개수 | ✍️ | ✍️ |

## 전체 회고

- 직접 만들어 보고 나서 Spring을 다르게 보게 된 점: ✍️
- 가장 어려웠던 단계와 이유: ✍️
- 실무에서 바로 써먹을 수 있을 것 같은 점: ✍️
- 더 공부하고 싶은 것 (예: AOP, 트랜잭션, Spring Security, WebFlux): ✍️
