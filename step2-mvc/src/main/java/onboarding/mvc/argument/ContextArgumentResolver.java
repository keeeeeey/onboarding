package onboarding.mvc.argument;

import java.lang.reflect.Parameter;
import onboarding.http.HttpRequest;
import onboarding.mvc.RequestContext;
import onboarding.mvc.mapping.HandlerExecution;

/**
 * HttpRequest, RequestContext 타입 파라미터에 현재 요청 객체를 넣어 준다.
 * (Spring에서 컨트롤러 파라미터로 HttpServletRequest를 받을 수 있는 것과 같다)
 */
public class ContextArgumentResolver implements ArgumentResolver {

    @Override
    public boolean supports(Parameter parameter) {
        Class<?> type = parameter.getType();
        return type == HttpRequest.class || type == RequestContext.class;
    }

    @Override
    public Object resolve(Parameter parameter, HandlerExecution handler, RequestContext context) {
        return parameter.getType() == HttpRequest.class ? context.request() : context;
    }
}
