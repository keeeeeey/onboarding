package onboarding.mvc.argument;

import java.lang.reflect.Parameter;
import onboarding.http.HttpStatus;
import onboarding.mvc.RequestContext;
import onboarding.mvc.ResponseStatusException;
import onboarding.mvc.annotation.RequestParam;
import onboarding.mvc.mapping.HandlerExecution;

/**
 * 쿼리스트링·폼 값을 파라미터에 넣는다.
 * - @RequestParam이 붙은 파라미터
 * - 애노테이션이 없는 단순 타입(String, int 등) 파라미터 (Spring과 같은 규칙, 이때는 필수가 아님)
 */
public class RequestParamArgumentResolver implements ArgumentResolver {

    @Override
    public boolean supports(Parameter parameter) {
        if (parameter.isAnnotationPresent(RequestParam.class)) {
            return true;
        }
        // 다른 애노테이션이 붙어 있으면(예: @LoginUser) 그 리졸버의 몫이므로 맡지 않는다
        return parameter.getAnnotations().length == 0 && TypeConverter.isSimpleType(parameter.getType());
    }

    @Override
    public Object resolve(Parameter parameter, HandlerExecution handler, RequestContext context) {
        RequestParam annotation = parameter.getAnnotation(RequestParam.class);
        String name = annotation == null || annotation.value().isEmpty() ? parameter.getName() : annotation.value();
        boolean required = annotation != null && annotation.required();

        String value = context.request().parameter(name).orElse(null);
        if (value == null && required) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "필수 파라미터가 없습니다: " + name);
        }
        return TypeConverter.convert(value, parameter.getType(), name);
    }
}
