package onboarding.mvc.adapter;

import onboarding.mvc.RequestContext;
import onboarding.mvc.view.ModelAndView;

/**
 * 특정 종류의 핸들러를 실행하는 방법을 아는 객체.
 *
 * 핸들러의 종류(애노테이션 메서드, 단계 1의 Handler 인터페이스 등)마다 실행 방법이 다르다.
 * 이 차이를 어댑터가 감싸 주므로 DispatcherServlet은 핸들러 종류를 몰라도 된다.
 */
public interface HandlerAdapter {

    /** 이 어댑터가 실행할 수 있는 핸들러인가? */
    boolean supports(Object handler);

    /** 핸들러를 실행하고 결과를 ModelAndView로 돌려준다. */
    ModelAndView handle(RequestContext context, Object handler) throws Exception;
}
