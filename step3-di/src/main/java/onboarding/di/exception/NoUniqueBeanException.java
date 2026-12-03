package onboarding.di.exception;

import java.util.Collection;
import java.util.stream.Collectors;

/** 요청한 타입의 빈이 둘 이상이라 어느 것을 넣을지 정할 수 없다. */
public class NoUniqueBeanException extends BeanException {
    public NoUniqueBeanException(Class<?> type, Collection<Class<?>> candidates) {
        super("타입에 맞는 빈이 여러 개입니다: " + type.getName() + " → 후보 "
                + candidates.stream().map(Class::getSimpleName).collect(Collectors.joining(", ")));
    }
}
