# 단계 2 설계 — MVC 프레임워크 만들기

> 작성일: ✍️ · 상태: 초안

## 1. 목표

컨트롤러 클래스에 `@Controller`, 메서드에 `@RequestMapping`만 붙이면 요청이 그 메서드로 연결되게 만든다. 단계 1의 `Handler` 구현체들을 컨트롤러 메서드로 옮기고, 화면(HTML)과 JSON 응답을 뷰로 분리한다.

## 2. 요구사항

### 기능

- [ ] `@Controller`, `@RequestMapping(value, method)` 애노테이션
- [ ] 시작 시 지정한 패키지를 스캔해 (메서드, 경로) → 컨트롤러 메서드 매핑을 만든다
- [ ] 경로 변수(`/articles/{id}`)를 지원한다
- [ ] 메서드 인자 바인딩: `HttpRequest`, `HttpResponse`, `Session`, `@RequestParam`, `@PathVariable`, 폼 → 객체
- [ ] 반환값 처리: `ModelAndView`, 뷰 이름 문자열, `"redirect:/경로"`, `@ResponseBody` 객체(JSON)
- [ ] 기존 `Handler` 인터페이스 방식도 계속 동작한다 (HandlerAdapter로 공존)
- [ ] 예외를 상태 코드로 바꾸는 공통 처리 (`@ExceptionHandler` 수준은 선택)
- [ ] 로그인이 필요한 경로를 공통으로 검사한다 (인터셉터, 선택)

### 범위 밖

`HttpServlet` 사용(단계 1 서버를 그대로 씀), 템플릿 엔진 도입 여부는 ✍️ 담당자 확인

## 3. 구조

```mermaid
classDiagram
    direction LR
    class DispatcherServlet {
        +service(request) HttpResponse
    }
    class HandlerMapping {
        <<interface>>
        +getHandler(request) Object
    }
    class AnnotationHandlerMapping {
        -Map~HandlerKey, HandlerExecution~ handlers
        +initialize()
    }
    class HandlerAdapter {
        <<interface>>
        +supports(handler) boolean
        +handle(request, response, handler) ModelAndView
    }
    class HandlerExecution {
        -Object controller
        -Method method
        +invoke(request, response) Object
    }
    class ArgumentResolver {
        <<interface>>
        +supports(parameter) boolean
        +resolve(parameter, request) Object
    }
    class ViewResolver {
        <<interface>>
        +resolve(viewName) View
    }
    class View {
        <<interface>>
        +render(model, request, response)
    }
    DispatcherServlet --> HandlerMapping
    DispatcherServlet --> HandlerAdapter
    DispatcherServlet --> ViewResolver
    HandlerMapping <|.. AnnotationHandlerMapping
    HandlerMapping <|.. ManualHandlerMapping
    HandlerAdapter <|.. AnnotationHandlerAdapter
    HandlerAdapter <|.. LegacyHandlerAdapter
    AnnotationHandlerMapping --> HandlerExecution
    AnnotationHandlerAdapter --> ArgumentResolver
    ViewResolver --> View
    View <|.. HtmlView
    View <|.. JsonView
    View <|.. RedirectView
```

패키지 계획:

```
onboarding
├── server, http, session       단계 1 그대로
├── mvc                          새 프레임워크 (도메인을 모름)
│   ├── annotation   (@Controller, @RequestMapping, @RequestParam, @PathVariable, @ResponseBody)
│   ├── DispatcherServlet
│   ├── mapping      (HandlerMapping, AnnotationHandlerMapping, ManualHandlerMapping, HandlerKey, PathPattern)
│   ├── adapter      (HandlerAdapter, AnnotationHandlerAdapter, LegacyHandlerAdapter)
│   ├── argument     (ArgumentResolver 구현들)
│   └── view         (ModelAndView, ViewResolver, HtmlView, JsonView, RedirectView)
└── app                          도메인 + 컨트롤러 (UserController, ArticleController)
```

## 4. 요청 처리 흐름

```mermaid
sequenceDiagram
    participant C as ConnectionHandler
    participant D as DispatcherServlet
    participant M as HandlerMapping
    participant A as HandlerAdapter
    participant R as ArgumentResolver
    participant Ctl as Controller 메서드
    participant V as ViewResolver / View
    C->>D: service(request)
    D->>M: getHandler(request)
    M-->>D: HandlerExecution
    D->>A: supports(handler)? → handle(...)
    A->>R: 파라미터마다 resolve
    R-->>A: 인자 값
    A->>Ctl: Method.invoke(controller, args)
    Ctl-->>A: 반환값 (뷰 이름, ModelAndView, 객체)
    A-->>D: ModelAndView
    D->>V: resolve(viewName) → render(model)
    V-->>D: HttpResponse
    D-->>C: HttpResponse
```

## 5. 핵심 설계 결정

| 결정 | 선택 | 이유 | 검토한 대안 |
| --- | --- | --- | --- |
| 매핑 생성 시점 | 서버 시작 시 한 번 스캔 | 요청마다 리플렉션으로 찾으면 느리고, 중복 매핑 오류를 시작할 때 발견할 수 있음 | 요청 시 탐색 |
| 클래스 스캔 | ✍️ 직접 구현(클래스패스 디렉터리 순회) 또는 Reflections 라이브러리 | 직접 구현하면 클래스로더 동작을 이해할 수 있음 | ClassGraph, Reflections |
| 매핑 키 | `(HttpMethod, PathPattern)` | 메서드가 다르면 다른 핸들러, 경로 변수 지원 | 경로만 키로 쓰고 메서드는 내부 분기 |
| 경로 변수 | `{id}`를 정규식으로 변환 | 구현이 단순함 | 세그먼트 단위 트리(Spring `PathPattern`) |
| 실행기 분리 | HandlerAdapter | 단계 1의 `Handler`와 애노테이션 방식을 함께 지원. 새 방식 추가 시 디스패처 수정 불필요 | 디스패처에서 `instanceof` 분기 |
| 인자 바인딩 | ArgumentResolver 목록을 차례로 검사 | 새 인자 타입을 추가할 때 기존 코드를 고치지 않음 (개방-폐쇄 원칙) | 어댑터 안의 `if` 분기 |
| 파라미터 이름 | `-parameters` 컴파일 옵션 + `Parameter.getName()` | `@RequestParam("name")`을 매번 쓰지 않아도 됨 | 애노테이션 값 필수 |
| 컨트롤러 생성 | 기본 생성자로 `newInstance` | 단계 3 전이라 의존성 주입이 없음. 생성 코드를 한곳에 모아 둠 | 정적 팩토리 |

## 6. 다음 단계를 위한 준비

- 컨트롤러를 만드는 코드는 `AnnotationHandlerMapping` 안의 한 메서드(`instantiate`)에만 둔다. 단계 3에서 "컨테이너에서 꺼내기"로 바뀐다.
- 컨트롤러가 의존하는 서비스는 지금은 컨트롤러 안에서 `new`로 만든다. 이 부분이 단계 3에서 생성자 주입으로 바뀐다는 것을 주석으로 표시해 둔다.
- `mvc` 패키지는 `app` 패키지를 참조하지 않는다 (프레임워크와 애플리케이션 분리).

## 7. 테스트 계획

| 대상 | 확인할 것 |
| --- | --- |
| `AnnotationHandlerMapping` | 테스트용 컨트롤러 패키지를 스캔해 매핑 개수, 메서드 구분, 경로 변수, 중복 매핑 예외 |
| `PathPattern` | `/articles/{id}`가 `/articles/3`과 맞고 `/articles/3/x`와 안 맞음, 변수 추출 |
| ArgumentResolver 각각 | 타입 변환(`int`, `long`), 값 없음, 필수 파라미터 누락 시 400 |
| `ViewResolver` | `redirect:` 처리, HTML 뷰, JSON 직렬화 |
| `DispatcherServlet` | 매핑 없음 404, 메서드 불일치 405, 컨트롤러 예외 500 |
| 시나리오 | 단계 1 시나리오가 그대로 통과하는지 (회귀 테스트) |

## 8. 일정

| 기간 | 할 일 |
| --- | --- |
| 1~2일차 | 이 문서 확정, Spring `DispatcherServlet.doDispatch` 읽기 |
| 3~5일차 | 애노테이션, 스캔, 매핑, 어댑터, 가장 단순한 뷰 |
| 6~8일차 | 경로 변수, ArgumentResolver, JSON 뷰, 리다이렉트, 기존 핸들러 이전 |
| 9~11일차 | 테스트, 예외 처리, 인터셉터(선택) |
| 12~14일차 | README, `step2` 태그 |

## 9. 열린 질문

- [ ] 클래스 스캔과 JSON 직렬화에 외부 라이브러리를 써도 되는지
- [ ] 템플릿 엔진을 직접 만들어야 하는지, 정적 HTML + 간단한 치환이면 되는지

## 변경 이력

| 날짜 | 내용 |
| --- | --- |
| ✍️ | 초안 작성 |
