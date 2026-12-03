package onboarding.di.exception;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 순환 참조: A를 만들려면 B가, B를 만들려면 A가 필요하다.
 * 생성자 주입에서는 어느 쪽도 먼저 만들 수 없으므로 실패한다.
 * 메시지에 순환 경로(A → B → A)를 보여줘 원인을 바로 찾을 수 있게 한다.
 */
public class CircularDependencyException extends BeanException {
    public CircularDependencyException(List<Class<?>> path) {
        super("순환 참조가 있습니다: " + path.stream().map(Class::getSimpleName).collect(Collectors.joining(" → ")));
    }
}
