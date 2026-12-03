package onboarding.mvc.adapter;

import onboarding.handler.Handler;
import onboarding.http.HttpResponse;
import onboarding.mvc.RequestContext;
import onboarding.mvc.view.ModelAndView;

/**
 * 단계 1의 Handler 인터페이스를 실행하는 어댑터.
 * 덕분에 기존 핸들러를 고치지 않고 새 프레임워크에서 계속 쓸 수 있다.
 * (Spring의 HttpRequestHandlerAdapter, SimpleControllerHandlerAdapter에 해당)
 */
public class LegacyHandlerAdapter implements HandlerAdapter {

    @Override
    public boolean supports(Object handler) {
        return handler instanceof Handler;
    }

    @Override
    public ModelAndView handle(RequestContext context, Object handler) {
        HttpResponse response = ((Handler) handler).handle(context.request());
        // 이미 완성된 응답이므로 "그 응답을 그대로 돌려주는 뷰"로 감싼다
        return new ModelAndView((model, request) -> response);
    }
}
