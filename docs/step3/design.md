# 단계 3 설계 — DI 컨테이너 만들기

> 작성일: ✍️ · 상태: 초안

## 1. 목표

`@Component` 계열 애노테이션이 붙은 클래스를 컨테이너가 찾아 생성하고, 생성자에 필요한 객체를 알아서 넣어준다. 단계 2에서 `new`로 만들던 컨트롤러, 서비스, 리포지토리를 모두 컨테이너가 관리하게 바꾼다.

## 2. 요구사항

### 기능

- [ ] `@Component`와, 이를 메타 애노테이션으로 가진 `@Controller`, `@Service`, `@Repository`
- [ ] 지정한 패키지를 스캔해 빈 후보 클래스를 모은다
- [ ] 생성자 주입: 생성자가 하나면 그것을, 여럿이면 `@Autowired`가 붙은 것을 사용한다
- [ ] 같은 타입은 한 번만 만든다 (싱글톤)
- [ ] 인터페이스 타입으로 요청하면 구현체를 찾아 준다
- [ ] 구현체가 없거나 둘 이상이면 원인이 드러나는 예외를 던진다
- [ ] 순환 참조를 감지하고 경로(`A → B → C → A`)를 예외 메시지에 보여준다
- [ ] 단계 2의 HandlerMapping이 컨트롤러를 컨테이너에서 가져온다
- [ ] (선택) `@Configuration` 클래스의 `@Bean` 메서드로 등록
- [ ] (선택) 빈 이름, `@Qualifier`, `@Primary`

### 범위 밖

필드 주입과 세터 주입, 프로토타입 스코프, AOP 프록시, 지연 초기화

## 3. 구조

```mermaid
classDiagram
    direction LR
    class ApplicationContext {
        +ApplicationContext(basePackage)
        +getBean(Class~T~) T
        +getBeansWithAnnotation(annotation) Collection
    }
    class BeanScanner {
        +scan(basePackage) Set~Class~
    }
    class BeanFactory {
        -Set~Class~ beanClasses
        -Map~Class, Object~ singletons
        -Deque~Class~ creating
        +initialize()
        +getBean(Class~T~) T
        -createBean(Class) Object
        -findConstructor(Class) Constructor
        -resolveImplementation(Class) Class
    }
    ApplicationContext --> BeanScanner
    ApplicationContext --> BeanFactory
    AnnotationHandlerMapping --> ApplicationContext : @Controller 빈 조회
```

패키지 계획:

```
onboarding
├── server, http, session, mvc   단계 2 그대로 (매핑의 컨트롤러 생성 부분만 변경)
├── di
│   ├── annotation  (@Component, @Controller, @Service, @Repository, @Autowired, @Configuration, @Bean)
│   ├── ApplicationContext
│   ├── BeanScanner
│   ├── BeanFactory
│   └── exception   (NoSuchBeanException, NoUniqueBeanException, CircularDependencyException)
└── app
```

## 4. 빈 생성 흐름

`UserController → UserService → UserRepository(인터페이스) → MemoryUserRepository`를 만드는 경우:

```mermaid
flowchart TD
    S[getBean UserController] --> C1{싱글톤에 있나?}
    C1 -- 있음 --> R[반환]
    C1 -- 없음 --> CY{생성 중 목록에 있나?}
    CY -- 있음 --> E[CircularDependencyException<br/>경로 출력]
    CY -- 없음 --> P[생성 중 목록에 추가]
    P --> K[생성자 선택]
    K --> A[파라미터 타입마다<br/>getBean 재귀 호출]
    A --> I{인터페이스인가?}
    I -- 예 --> IM[구현체 찾기<br/>0개·2개 이상이면 예외]
    I -- 아니오 --> N
    IM --> N[newInstance args]
    N --> SV[싱글톤에 저장<br/>생성 중 목록에서 제거]
    SV --> R
```

## 5. 핵심 설계 결정

| 결정 | 선택 | 이유 | 검토한 대안 |
| --- | --- | --- | --- |
| 주입 방식 | 생성자 주입만 지원 | 필드를 `final`로 둘 수 있고, 의존성이 생성자에 드러나며, 테스트에서 `new`로 쉽게 만들 수 있음 | 필드 주입(리플렉션으로 `private` 필드 수정), 세터 주입 |
| 생성 시점 | 컨테이너 시작 시 모두 생성 | 설정 오류(구현체 없음, 순환 참조)를 시작할 때 발견 | 처음 요청될 때 생성(지연) |
| 생성 순서 | 의존성을 따라 재귀 생성 (DFS) | 별도 정렬 없이 필요한 것부터 만들어짐 | 위상 정렬 후 순서대로 생성 |
| 순환 참조 감지 | "생성 중" 스택(`Deque`) | 스택을 그대로 출력하면 순환 경로가 됨 | 방문 표시만 사용 (경로를 알 수 없음) |
| 애노테이션 판별 | 메타 애노테이션까지 재귀 검사 | `@Service`가 `@Component`를 품고 있으므로 | 애노테이션 목록 하드코딩 |
| 저장소 키 | 구체 클래스 | 같은 클래스는 하나. 인터페이스 조회는 `isAssignableFrom`으로 찾기 | 빈 이름 문자열 |
| 컨테이너 공개 범위 | `ApplicationContext`만 외부에 노출 | 스캔과 생성은 내부 구현이므로 | `BeanFactory` 직접 노출 |

## 6. 단계 2와 연결하는 방법

1. `Application`에서 `new ApplicationContext("onboarding.app")`로 컨테이너를 만든다.
2. `AnnotationHandlerMapping`은 패키지를 직접 스캔하지 않고 `context.getBeansWithAnnotation(Controller.class)`로 컨트롤러를 받는다.
3. 컨트롤러 안의 `new UserService(...)`를 지우고 생성자 파라미터로 바꾼다.
4. (선택) 프레임워크 구성 요소(`DispatcherServlet`, `ViewResolver` 등)도 빈으로 등록할지 정한다. ✍️

## 7. 테스트 계획

테스트용 패키지(`src/test/java/.../fixture`)에 상황별 클래스를 따로 만들어 스캔한다.

| 상황 | 기대 결과 |
| --- | --- |
| 의존성 없는 빈 | 생성되고 같은 인스턴스가 반환됨 |
| 생성자 주입 3단계 체인 | 모두 생성, 주입된 객체가 컨테이너의 싱글톤과 같음 |
| 인터페이스로 조회 | 구현체 반환 |
| 구현체 0개 | `NoSuchBeanException` |
| 구현체 2개 | `NoUniqueBeanException` (후보 이름 포함) |
| `A → B → A` | `CircularDependencyException` (경로 포함) |
| 생성자 여럿, `@Autowired` 없음 | 원인이 드러나는 예외 |
| `@Service`로 등록 | 메타 애노테이션으로 인식 |
| 단계 1·2 시나리오 | 그대로 통과 (회귀) |

## 8. 일정

| 기간 | 할 일 |
| --- | --- |
| 1~2일차 | 이 문서 확정, 『토비의 스프링』 1장, `DefaultListableBeanFactory` 훑기 |
| 3~5일차 | 스캐너, 메타 애노테이션, 생성자 주입, 싱글톤 |
| 6~8일차 | 인터페이스 조회, 예외 3종, 순환 참조, 단계 2와 연결 |
| 9~11일차 | 테스트, `@Bean` 방식(선택) |
| 12~14일차 | README, `step3` 태그 |

## 9. 열린 질문

- [ ] 필드 주입도 구현해야 하는지
- [ ] `@Configuration`/`@Bean`이 필수인지

## 변경 이력

| 날짜 | 내용 |
| --- | --- |
| ✍️ | 초안 작성 |
