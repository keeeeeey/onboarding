package onboarding.mvc.argument;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Parameter;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import onboarding.mvc.RequestContext;
import onboarding.mvc.mapping.HandlerExecution;

/**
 * 폼 값을 record 객체로 묶어서 넣는다.
 * 예: record SignUpForm(String userId, String password, String name)
 *     → 요청 파라미터 userId, password, name을 읽어 new SignUpForm(...)을 호출한다
 *
 * (Spring의 @ModelAttribute 바인딩에 해당. Spring도 애노테이션 없는 객체 파라미터를 이렇게 처리한다)
 */
public class RecordArgumentResolver implements ArgumentResolver {

    @Override
    public boolean supports(Parameter parameter) {
        // 다른 애노테이션이 없는 record 타입
        return parameter.getAnnotations().length == 0 && parameter.getType().isRecord();
    }

    @Override
    public Object resolve(Parameter parameter, HandlerExecution handler, RequestContext context) {
        Class<?> recordType = parameter.getType();
        RecordComponent[] components = recordType.getRecordComponents();  // record의 필드 목록

        // 필드마다 같은 이름의 요청 파라미터를 꺼내 타입을 맞춘다
        Object[] values = new Object[components.length];
        for (int i = 0; i < components.length; i++) {
            RecordComponent component = components[i];
            String raw = context.request().parameter(component.getName()).orElse(null);
            values[i] = TypeConverter.convert(raw, component.getType(), component.getName());
        }

        try {
            // record의 기본 생성자(모든 필드를 받는 생성자)를 필드 타입 순서로 찾아 호출한다
            Class<?>[] types = Arrays.stream(components).map(RecordComponent::getType).toArray(Class<?>[]::new);
            Constructor<?> constructor = recordType.getDeclaredConstructor(types);
            constructor.setAccessible(true);
            return constructor.newInstance(values);
        } catch (InvocationTargetException e) {
            // record 생성자 안에서 검증 예외를 던졌다면 그 예외를 그대로 전달한다
            if (e.getCause() instanceof RuntimeException cause) {
                throw cause;
            }
            throw new IllegalStateException(e);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("record를 만들 수 없습니다: " + recordType, e);
        }
    }
}
