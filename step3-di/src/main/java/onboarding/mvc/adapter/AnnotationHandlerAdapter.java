package onboarding.mvc.adapter;

import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;
import onboarding.http.HttpResponse;
import onboarding.mvc.RequestContext;
import onboarding.mvc.annotation.ResponseBody;
import onboarding.mvc.argument.ArgumentResolver;
import onboarding.mvc.argument.ContextArgumentResolver;
import onboarding.mvc.argument.PathVariableArgumentResolver;
import onboarding.mvc.argument.RecordArgumentResolver;
import onboarding.mvc.argument.RequestParamArgumentResolver;
import onboarding.mvc.mapping.HandlerExecution;
import onboarding.mvc.view.JsonView;
import onboarding.mvc.view.ModelAndView;

/**
 * @RequestMapping 메서드(HandlerExecution)를 실행하는 어댑터.
 *
 *   1. 메서드 파라미터마다 알맞은 ArgumentResolver로 인자 값을 만든다
 *   2. 리플렉션으로 메서드를 호출한다
 *   3. 반환값을 ModelAndView로 바꾼다 (@ResponseBody면 JSON, 문자열이면 뷰 이름 등)
 *
 * (Spring의 RequestMappingHandlerAdapter에 해당)
 */
public class AnnotationHandlerAdapter implements HandlerAdapter {

    private final List<ArgumentResolver> argumentResolvers = new ArrayList<>();

    /**
     * @param customResolvers 애플리케이션이 추가하는 리졸버 (예: @LoginUser). 기본 리졸버보다 먼저 검사한다
     */
    public AnnotationHandlerAdapter(List<ArgumentResolver> customResolvers) {
        argumentResolvers.addAll(customResolvers);
        argumentResolvers.add(new ContextArgumentResolver());       // HttpRequest, RequestContext
        argumentResolvers.add(new PathVariableArgumentResolver());  // @PathVariable
        argumentResolvers.add(new RequestParamArgumentResolver());  // @RequestParam, 단순 타입
        argumentResolvers.add(new RecordArgumentResolver());        // 폼 → record (가장 마지막)
    }

    @Override
    public boolean supports(Object handler) {
        return handler instanceof HandlerExecution;
    }

    @Override
    public ModelAndView handle(RequestContext context, Object handler) throws Exception {
        HandlerExecution execution = (HandlerExecution) handler;
        Object[] args = resolveArguments(execution, context);   // 1. 인자 준비
        Object result = execution.invoke(args);                 // 2. 호출
        return toModelAndView(execution, result);               // 3. 반환값 처리
    }

    // 파라미터 하나하나에 대해 "이 파라미터를 처리할 수 있는" 첫 리졸버를 찾아 값을 만든다
    private Object[] resolveArguments(HandlerExecution execution, RequestContext context) {
        Parameter[] parameters = execution.method().getParameters();
        Object[] args = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            Parameter parameter = parameters[i];
            ArgumentResolver resolver = argumentResolvers.stream()
                    .filter(r -> r.supports(parameter))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "처리할 수 없는 파라미터: " + parameter + " in " + execution));
            args[i] = resolver.resolve(parameter, execution, context);
        }
        return args;
    }

    // 반환값 종류에 따라 ModelAndView를 만든다 (Spring의 HandlerMethodReturnValueHandler 역할)
    private ModelAndView toModelAndView(HandlerExecution execution, Object result) {
        // @ResponseBody가 메서드나 클래스에 있으면 반환값을 JSON으로
        if (execution.method().isAnnotationPresent(ResponseBody.class)
                || execution.controller().getClass().isAnnotationPresent(ResponseBody.class)) {
            return new ModelAndView(new JsonView(result));
        }
        if (result instanceof ModelAndView modelAndView) {
            return modelAndView;                    // 이미 ModelAndView
        }
        if (result instanceof String viewName) {
            return new ModelAndView(viewName);      // "index", "redirect:/" 같은 뷰 이름
        }
        if (result instanceof HttpResponse response) {
            return new ModelAndView((model, request) -> response);  // 완성된 응답
        }
        throw new IllegalStateException("처리할 수 없는 반환 타입: " + execution);
    }
}
