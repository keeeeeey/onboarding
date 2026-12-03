package onboarding.app.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import onboarding.app.user.User;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * @LoginUser 파라미터에 세션의 로그인 회원을 넣는다.
 *
 * 단계 2의 ArgumentResolver와 하는 일이 같다. 인터페이스 이름과 메서드 시그니처만 다르다:
 *   supports(Parameter)            → supportsParameter(MethodParameter)
 *   resolve(Parameter, ..., ctx)   → resolveArgument(MethodParameter, ..., NativeWebRequest, ...)
 */
public class LoginUserArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(LoginUser.class) && parameter.getParameterType() == User.class;
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        // getSession(false): 세션이 없으면 새로 만들지 않고 null (단계 2의 RequestContext.getSession()과 같음)
        HttpSession session = request == null ? null : request.getSession(false);
        return session == null ? null : session.getAttribute(SessionKeys.LOGIN_USER);
    }
}
