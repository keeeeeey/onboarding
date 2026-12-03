package onboarding.app.web;

import onboarding.di.annotation.Component;
import java.lang.reflect.Parameter;
import onboarding.app.user.User;
import onboarding.mvc.RequestContext;
import onboarding.mvc.argument.ArgumentResolver;
import onboarding.mvc.mapping.HandlerExecution;

/**
 * @LoginUser 파라미터에 세션의 로그인 회원을 넣는다.
 * 단계 1의 LoginUserFinder가 하던 일을 프레임워크 확장 지점(ArgumentResolver)으로 옮긴 것이다.
 */
@Component  // 빈으로 등록하면 Application이 getBeansOfType(ArgumentResolver.class)로 찾아 프레임워크에 넘긴다
public class LoginUserArgumentResolver implements ArgumentResolver {

    @Override
    public boolean supports(Parameter parameter) {
        return parameter.isAnnotationPresent(LoginUser.class) && parameter.getType() == User.class;
    }

    @Override
    public Object resolve(Parameter parameter, HandlerExecution handler, RequestContext context) {
        return context.getSession()                                                     // 세션이 있으면
                .flatMap(session -> session.getAttribute(SessionKeys.LOGIN_USER, User.class))  // 로그인 회원을 꺼내고
                .orElse(null);                                                          // 없으면 null
    }
}
