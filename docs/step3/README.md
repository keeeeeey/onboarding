# 단계 3 — DI 컨테이너 만들기

애노테이션 기반 DI 컨테이너입니다. `@Component` 계열 클래스를 스캔해 싱글톤으로 만들고, 생성자에 필요한 의존성을 자동으로 넣어줍니다. 단계 2의 MVC 프레임워크는 이제 컨트롤러를 이 컨테이너에서 받습니다.

## 사용 예

```java
@Service
public class UserService {
    private final UserRepository userRepository;   // 인터페이스

    public UserService(UserRepository userRepository) {  // 생성자 하나 → 자동 주입
        this.userRepository = userRepository;
    }
}

@Repository
public class MemoryUserRepository implements UserRepository { ... }

// 시작
ApplicationContext context = new ApplicationContext("onboarding.app");
UserService service = context.getBean(UserService.class);
```

## 빈이 만들어지는 과정

```mermaid
flowchart LR
    A[패키지 스캔] --> B[@Component 계열 클래스 수집<br/>메타 애노테이션 포함]
    B --> C[클래스마다 getBean]
    C --> D[생성자 선택]
    D --> E[파라미터마다 getBean 재귀]
    E --> F[newInstance]
    F --> G[싱글톤 저장소]
```

## 왜 이렇게 설계했는가

**생성자 주입만 지원한다.** 의존성이 생성자에 모두 드러나고, 필드를 `final`로 둘 수 있으며, 테스트에서는 컨테이너 없이 `new`로 가짜 객체를 넣을 수 있습니다. Spring 팀도 생성자 주입을 권장합니다.

**시작할 때 모든 빈을 만든다.** 구현체가 없거나, 둘 이상이거나, 순환 참조가 있는 설정 오류를 첫 요청이 아니라 서버를 띄울 때 알 수 있습니다.

**"생성 중" 스택으로 순환 참조를 잡는다.** 빈을 만들기 시작할 때 스택에 넣고, 끝나면 뺍니다. 만드는 도중에 이미 스택에 있는 클래스를 다시 만나면 순환이고, 스택 내용이 그대로 순환 경로가 됩니다.

**메타 애노테이션을 재귀로 검사한다.** `@Service`, `@Controller`는 `@Component`를 품고 있습니다. 목록을 하드코딩하지 않아서 새 스테레오타입 애노테이션을 추가해도 컨테이너 코드는 바뀌지 않습니다.

✍️ 단계 2와 연결하면서 바꾼 부분, 프레임워크 구성 요소도 빈으로 만들었는지

## Spring에서는 이걸 어떻게 하는가

| 직접 만든 것 | Spring에서 해당하는 것 |
| --- | --- |
| `ApplicationContext` | `AnnotationConfigApplicationContext` (Boot는 `AnnotationConfigServletWebServerApplicationContext`) |
| `BeanScanner` | `ClassPathBeanDefinitionScanner` (`@ComponentScan`) |
| 빈 후보 클래스 목록 | `BeanDefinition` (클래스 외에 스코프, 지연 여부 등 메타데이터) |
| `BeanFactory` | `DefaultListableBeanFactory` |
| 싱글톤 저장소 | `DefaultSingletonBeanRegistry.singletonObjects` |
| 생성자 선택과 주입 | `ConstructorResolver`, `AutowiredAnnotationBeanPostProcessor` |
| 순환 참조 감지 | `singletonsCurrentlyInCreation`, `BeanCurrentlyInCreationException` |
| 예외 3종 | `NoSuchBeanDefinitionException`, `NoUniqueBeanDefinitionException`, `BeanCurrentlyInCreationException` |
| 메타 애노테이션 검사 | `AnnotatedElementUtils`, `MergedAnnotations` |

가장 큰 차이: Spring은 "빈 정의(`BeanDefinition`)를 모으는 단계"와 "빈을 만드는 단계"를 나누고, 그 사이에 `BeanFactoryPostProcessor`와 `BeanPostProcessor`로 끼어들 수 있게 해 둡니다. `@Transactional` 같은 AOP 프록시도 이 확장 지점에서 만들어집니다.

## 테스트

✍️ 상황별 테스트 결과 (정상 주입, 구현체 없음, 중복, 순환 참조), 단계 1·2 회귀 결과

## 회고

- DI를 직접 만들면서 이해하게 된 것: ✍️
- 어려웠던 것과 해결 방법: ✍️
- 아직 모르는 것 (예: 프록시, 스코프): ✍️
