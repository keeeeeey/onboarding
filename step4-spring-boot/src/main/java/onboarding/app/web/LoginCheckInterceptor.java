package onboarding.app.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.server.ResponseStatusException;

/**
 * @LoginRequired가 붙은 메서드를 호출하기 전에 로그인 여부를 확인한다.
 *
 * 단계 2의 LoginCheckInterceptor와 같다. 차이점:
 *   - 핸들러 타입이 HandlerExecution 대신 Spring의 HandlerMethod
 *   - preHandle이 boolean을 돌려준다 (false면 중단). 여기서는 단계 2처럼 예외를 던져 막는다
 */
public class LoginCheckInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 컨트롤러 메서드가 아니거나(정적 파일 등) @LoginRequired가 없으면 통과
        if (!(handler instanceof HandlerMethod method) || !method.hasMethodAnnotation(LoginRequired.class)) {
            return true;
        }
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(SessionKeys.LOGIN_USER) == null) {
            // 이 예외는 GlobalExceptionHandler가 401 응답으로 바꾼다
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다");
        }
        return true;  // 계속 진행
    }
}
