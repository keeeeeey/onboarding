package onboarding.mvc;

import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;
import onboarding.mvc.adapter.HandlerAdapter;
import onboarding.mvc.mapping.HandlerMapping;
import onboarding.mvc.view.ModelAndView;
import onboarding.mvc.view.View;
import onboarding.mvc.view.ViewResolver;
import onboarding.session.SessionManager;

/**
 * 모든 요청이 처음 도착하는 곳 (프론트 컨트롤러).
 *
 * 직접 요청을 처리하지 않고, 처리 순서만 정해서 각 구성 요소에 일을 나눠 준다:
 *   1. HandlerMapping    : 이 요청을 누가 처리하나?
 *   2. HandlerInterceptor: 실행 전에 공통 검사 (로그인 확인 등)
 *   3. HandlerAdapter    : 그 핸들러를 어떻게 실행하나?
 *   4. ViewResolver/View : 결과를 어떤 응답으로 바꾸나?
 *   5. ExceptionResolver : 중간에 예외가 나면 어떤 응답으로 바꾸나?
 *
 * 구성 요소를 목록(List)과 인터페이스로 받으므로, 새 방식을 추가해도 이 클래스는 바뀌지 않는다.
 * (Spring의 DispatcherServlet.doDispatch()와 같은 구조)
 */
public class DispatcherServlet {

    private static final Logger log = Logger.getLogger(DispatcherServlet.class.getName());

    private final List<HandlerMapping> handlerMappings;          // 앞에서부터 차례로 물어본다
    private final List<HandlerAdapter> handlerAdapters;          // 핸들러를 지원하는 첫 어댑터를 쓴다
    private final List<HandlerInterceptor> interceptors;         // 모든 요청에 차례로 적용
    private final List<ExceptionResolver> exceptionResolvers;    // 예외를 처리할 수 있는 첫 리졸버를 쓴다
    private final ViewResolver viewResolver;                     // 뷰 이름 → View
    private final SessionManager sessionManager;                 // 세션 저장소

    public DispatcherServlet(List<HandlerMapping> handlerMappings,
                             List<HandlerAdapter> handlerAdapters,
                             List<HandlerInterceptor> interceptors,
                             List<ExceptionResolver> exceptionResolvers,
                             ViewResolver viewResolver,
                             SessionManager sessionManager) {
        // List.copyOf: 바깥에서 목록을 바꿔도 영향받지 않도록 읽기 전용 복사본을 만든다
        this.handlerMappings = List.copyOf(handlerMappings);
        this.handlerAdapters = List.copyOf(handlerAdapters);
        this.interceptors = List.copyOf(interceptors);
        this.exceptionResolvers = List.copyOf(exceptionResolvers);
        this.viewResolver = viewResolver;
        this.sessionManager = sessionManager;
    }

    /** 요청 하나를 처리해 응답을 돌려준다. ConnectionHandler가 호출한다. */
    public HttpResponse service(HttpRequest request) {
        RequestContext context = new RequestContext(request, sessionManager);  // 요청마다 새로 만든다
        HttpResponse response = doDispatch(context);
        context.applySessionCookie(response);   // 세션이 생겼거나 사라졌으면 쿠키 반영
        return response;
    }

    private HttpResponse doDispatch(RequestContext context) {
        try {
            // 1. 핸들러 찾기
            Object handler = getHandler(context.request());
            if (handler == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "페이지를 찾을 수 없습니다");
            }

            // 2. 인터셉터 (막고 싶으면 예외를 던진다)
            for (HandlerInterceptor interceptor : interceptors) {
                interceptor.preHandle(context, handler);
            }

            // 3. 핸들러 실행 → 모델과 뷰
            ModelAndView modelAndView = getAdapter(handler).handle(context, handler);

            // 4. 뷰 렌더링 → 응답
            return render(modelAndView, context.request());
        } catch (Exception e) {
            // 5. 예외 → 응답
            return resolveException(e);
        }
    }

    // 매핑 목록에 차례로 물어보고, 처음으로 핸들러를 돌려준 것을 쓴다
    private Object getHandler(HttpRequest request) {
        for (HandlerMapping mapping : handlerMappings) {
            Object handler = mapping.getHandler(request);
            if (handler != null) {
                return handler;
            }
        }
        return null;
    }

    // 이 핸들러를 실행할 줄 아는 어댑터를 찾는다
    private HandlerAdapter getAdapter(Object handler) {
        return handlerAdapters.stream()
                .filter(adapter -> adapter.supports(handler))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("핸들러를 실행할 어댑터가 없습니다: " + handler));
    }

    // ModelAndView에 View 객체가 있으면 그대로, 뷰 이름만 있으면 ViewResolver로 찾아서 렌더링
    private HttpResponse render(ModelAndView modelAndView, HttpRequest request) {
        View view = modelAndView.view() != null
                ? modelAndView.view()
                : viewResolver.resolve(modelAndView.viewName());
        return view.render(modelAndView.model(), request);
    }

    private HttpResponse resolveException(Exception e) {
        // 애플리케이션이 등록한 규칙을 먼저 적용
        for (ExceptionResolver resolver : exceptionResolvers) {
            Optional<HttpResponse> response = resolver.resolve(e);
            if (response.isPresent()) {
                return response.get();
            }
        }
        // 프레임워크 기본 규칙: ResponseStatusException은 그 상태 코드로
        if (e instanceof ResponseStatusException statusException) {
            return HttpResponse.text(statusException.status(), statusException.getMessage());
        }
        // 그 밖의 예외는 서버 오류
        log.log(Level.SEVERE, "요청 처리 중 예외", e);
        return HttpResponse.text(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다");
    }
}
