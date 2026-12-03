package onboarding.mvc.argument;

import java.lang.reflect.Parameter;
import onboarding.mvc.RequestContext;
import onboarding.mvc.mapping.HandlerExecution;

/**
 * 컨트롤러 메서드의 파라미터 하나에 넣을 값을 만든다.
 * 새로운 종류의 파라미터가 필요하면 리졸버 하나만 추가하면 된다 (어댑터 코드는 그대로).
 * (Spring의 HandlerMethodArgumentResolver에 해당)
 */
public interface ArgumentResolver {

    /** 이 파라미터를 처리할 수 있는가? (보통 타입이나 애노테이션으로 판단) */
    boolean supports(Parameter parameter);

    /** 파라미터에 넣을 값을 만든다. */
    Object resolve(Parameter parameter, HandlerExecution handler, RequestContext context);
}
