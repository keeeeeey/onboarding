package onboarding.di.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 빈(컨테이너가 만들고 관리하는 객체)으로 등록할 클래스라는 표시.
 * 컨테이너가 시작할 때 패키지를 스캔해 이 애노테이션이 붙은 클래스의 객체를 만든다.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)  // 실행 중 리플렉션으로 읽어야 하므로 RUNTIME
public @interface Component {
}
