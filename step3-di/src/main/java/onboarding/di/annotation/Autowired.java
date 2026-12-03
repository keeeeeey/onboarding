package onboarding.di.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 생성자가 여러 개일 때 컨테이너가 사용할 생성자를 고르는 표시.
 * 생성자가 하나뿐이면 붙이지 않아도 그 생성자를 쓴다.
 */
@Target(ElementType.CONSTRUCTOR)
@Retention(RetentionPolicy.RUNTIME)  // 실행 중 리플렉션으로 읽어야 하므로 RUNTIME
public @interface Autowired {
}
