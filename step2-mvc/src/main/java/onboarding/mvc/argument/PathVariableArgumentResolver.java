package onboarding.mvc.argument;

import java.lang.reflect.Parameter;
import java.util.Map;
import onboarding.mvc.RequestContext;
import onboarding.mvc.annotation.PathVariable;
import onboarding.mvc.mapping.HandlerExecution;

/** @PathVariable 파라미터에 경로 변수 값을 넣는다. 예: /articles/3 → id=3 */
public class PathVariableArgumentResolver implements ArgumentResolver {

    @Override
    public boolean supports(Parameter parameter) {
        return parameter.isAnnotationPresent(PathVariable.class);
    }

    @Override
    public Object resolve(Parameter parameter, HandlerExecution handler, RequestContext context) {
        PathVariable annotation = parameter.getAnnotation(PathVariable.class);
        // 애노테이션에 이름이 없으면 자바 파라미터 이름을 쓴다 (-parameters 옵션 덕분에 "id"처럼 읽힌다)
        String name = annotation.value().isEmpty() ? parameter.getName() : annotation.value();
        // 매핑할 때 이미 맞는 것을 확인했으므로 여기서는 값만 다시 꺼낸다
        Map<String, String> variables = handler.pattern().match(context.request().path()).orElseThrow();
        return TypeConverter.convert(variables.get(name), parameter.getType(), name);
    }
}
