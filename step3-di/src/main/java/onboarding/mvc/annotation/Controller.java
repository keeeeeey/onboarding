package onboarding.mvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import onboarding.di.annotation.Component;

/**
 * 이 클래스가 요청을 처리하는 컨트롤러라는 표시.
 *
 * 단계 3: @Component를 메타 애노테이션으로 붙였다.
 * 그래서 DI 컨테이너가 컨트롤러도 빈으로 만들고, 생성자에 서비스를 주입해 준다.
 */
@Target(ElementType.TYPE)            // 클래스에만 붙일 수 있다
@Retention(RetentionPolicy.RUNTIME)  // 실행 중에도 남아 있어야 리플렉션으로 읽을 수 있다 (기본값 CLASS면 읽을 수 없음)
@Component                           // 컨트롤러도 빈이다
public @interface Controller {
}
