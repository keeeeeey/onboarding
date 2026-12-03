# 단계 2 — MVC 프레임워크 만들기

애노테이션 기반 MVC 프레임워크입니다. 컨트롤러 메서드에 `@RequestMapping`을 붙이면 요청이 연결되고, 반환값은 HTML, JSON, 리다이렉트 중 알맞은 뷰로 렌더링됩니다.

## 사용 예

```java
@Controller
public class ArticleController {

    @RequestMapping(value = "/articles/{id}", method = HttpMethod.GET)
    public ModelAndView show(@PathVariable long id) {
        Article article = articleService.findById(id);
        return new ModelAndView("article/show").addObject("article", article);
    }

    @RequestMapping(value = "/articles", method = HttpMethod.POST)
    public String create(ArticleForm form, Session session) {
        articleService.write(form, session.loginUser());
        return "redirect:/articles";
    }
}
```

## 요청 처리 흐름

```mermaid
flowchart LR
    A[DispatcherServlet] --> B{HandlerMapping<br/>목록에서 찾기}
    B -- 없음 --> N[404]
    B --> C{HandlerAdapter<br/>supports?}
    C --> D[ArgumentResolver로<br/>인자 준비]
    D --> E[Method.invoke]
    E --> F[ModelAndView]
    F --> G[ViewResolver]
    G --> H1[HtmlView]
    G --> H2[JsonView]
    G --> H3[RedirectView]
```

## 왜 이렇게 설계했는가

**매핑은 시작할 때 한 번만 만든다.** 요청마다 리플렉션으로 메서드를 찾으면 느리고, 같은 경로를 두 메서드가 선언한 실수를 요청이 들어와야 알 수 있습니다. 시작할 때 스캔하면 중복 매핑을 바로 예외로 알릴 수 있습니다.

**HandlerMapping과 HandlerAdapter를 나눴다.** "어떤 핸들러인가"와 "그 핸들러를 어떻게 실행하는가"는 서로 다른 문제입니다. 덕분에 단계 1의 `Handler` 구현체와 새 애노테이션 컨트롤러가 함께 동작하고, 새 방식을 추가해도 `DispatcherServlet`은 바뀌지 않습니다.

**인자 바인딩을 ArgumentResolver 목록으로 만들었다.** 새로운 인자 타입이 필요하면 리졸버 하나만 추가합니다. 어댑터 안에 `if` 분기를 늘리지 않아도 됩니다.

**뷰를 인터페이스로 분리했다.** 컨트롤러는 "무엇을 보여줄지"(뷰 이름과 모델)만 정하고, "어떻게 보여줄지"(HTML, JSON)는 뷰가 정합니다.

✍️ 클래스 스캔을 직접 구현했는지 라이브러리를 썼는지, 그 이유

## Spring에서는 이걸 어떻게 하는가

| 직접 만든 것 | Spring MVC에서 해당하는 것 |
| --- | --- |
| `DispatcherServlet` | `DispatcherServlet.doDispatch()` |
| `AnnotationHandlerMapping` | `RequestMappingHandlerMapping` (`@RequestMapping` 정보를 `RequestMappingInfo`로 등록) |
| `HandlerExecution` | `HandlerMethod` |
| `AnnotationHandlerAdapter` | `RequestMappingHandlerAdapter` |
| `LegacyHandlerAdapter` | `SimpleControllerHandlerAdapter`, `HttpRequestHandlerAdapter` |
| `ArgumentResolver` | `HandlerMethodArgumentResolver` (`RequestParamMethodArgumentResolver` 등 30여 개) |
| 반환값 처리 | `HandlerMethodReturnValueHandler` |
| `ViewResolver`, `HtmlView` | `ViewResolver`, `ThymeleafViewResolver` |
| `JsonView`, `@ResponseBody` | `HttpMessageConverter` (`MappingJackson2HttpMessageConverter`) |
| `RedirectView` | `RedirectView`, `UrlBasedViewResolver`의 `redirect:` 접두사 |
| 경로 변수 정규식 | `PathPattern` (세그먼트 단위로 미리 파싱해 정규식보다 빠름) |
| 로그인 검사 | `HandlerInterceptor.preHandle` |

✍️ 실제 Spring 소스를 읽고 다르게 동작하는 점이 있으면 추가

## 테스트

✍️ 테스트 대상과 개수, 단계 1 시나리오 회귀 테스트 결과

## 회고

- 리플렉션을 쓰면서 알게 된 것: ✍️
- 어려웠던 것과 해결 방법: ✍️
- 아직 모르는 것: ✍️
- 단계 3에서 바꾸고 싶은 구조 (특히 컨트롤러 생성 부분): ✍️
