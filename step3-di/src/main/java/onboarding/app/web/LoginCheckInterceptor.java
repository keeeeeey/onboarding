package onboarding.app.web;

import onboarding.di.annotation.Component;
import onboarding.app.user.User;
import onboarding.http.HttpStatus;
import onboarding.mvc.HandlerInterceptor;
import onboarding.mvc.RequestContext;
import onboarding.mvc.ResponseStatusException;
import onboarding.mvc.mapping.HandlerExecution;

/**
 * @LoginRequired가 붙은 메서드를 호출하기 전에 로그인 여부를 확인한다.
 * 단계 1에서는 핸들러마다 반복하던 로그인 확인 코드가 여기 한곳으로 모였다.
 */
@Component  // getBeansOfType(HandlerInterceptor.class)로 등록된다
public class LoginCheckInterceptor implements HandlerInterceptor {

    @Override
    public void preHandle(RequestContext context, Object handler) {
        // 애노테이션 컨트롤러가 아니거나(정적 파일 등) @LoginRequired가 없으면 검사하지 않는다
        if (!(handler instanceof HandlerExecution execution)
                || !execution.method().isAnnotationPresent(LoginRequired.class)) {
            return;
        }
        boolean loggedIn = context.getSession()
                .flatMap(session -> session.getAttribute(SessionKeys.LOGIN_USER, User.class))
                .isPresent();
        if (!loggedIn) {
            // 예외를 던지면 컨트롤러는 실행되지 않고 DispatcherServlet이 401로 응답한다
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다");
        }
    }
}
