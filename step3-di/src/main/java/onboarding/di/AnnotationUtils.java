package onboarding.di;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.util.HashSet;
import java.util.Set;

/**
 * 메타 애노테이션까지 따라가며 애노테이션이 있는지 확인한다.
 *
 * 예: UserService에는 @Service만 붙어 있지만, @Service 선언에 @Component가 붙어 있으므로
 *     hasAnnotation(UserService.class, Component.class)는 true다.
 *
 * 그냥 isAnnotationPresent(Component.class)로 검사하면 false가 나온다.
 * (Spring의 AnnotatedElementUtils, MergedAnnotations에 해당)
 */
public final class AnnotationUtils {

    private AnnotationUtils() {
    }

    public static boolean hasAnnotation(AnnotatedElement element, Class<? extends Annotation> target) {
        return hasAnnotation(element, target, new HashSet<>());
    }

    // visited: 이미 살펴본 애노테이션. @Retention은 자기 자신에게도 붙어 있어서, 기록하지 않으면 무한 반복한다
    private static boolean hasAnnotation(AnnotatedElement element, Class<? extends Annotation> target,
                                         Set<Class<?>> visited) {
        for (Annotation annotation : element.getAnnotations()) {
            Class<? extends Annotation> type = annotation.annotationType();
            if (type == target) {
                return true;                         // 직접 붙어 있음
            }
            // java.lang.annotation 같은 JDK 애노테이션은 따라갈 필요가 없다
            if (type.getName().startsWith("java.") || !visited.add(type)) {
                continue;
            }
            if (hasAnnotation(type, target, visited)) {
                return true;                         // 애노테이션의 애노테이션(메타)에 있음
            }
        }
        return false;
    }
}
