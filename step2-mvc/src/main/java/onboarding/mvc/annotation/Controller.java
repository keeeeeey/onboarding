package onboarding.mvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 이 클래스가 요청을 처리하는 컨트롤러라는 표시.
 * 서버가 시작할 때 이 애노테이션이 붙은 클래스를 찾아 객체를 만들고 매핑을 등록한다.
 */
@Target(ElementType.TYPE)            // 클래스에만 붙일 수 있다
@Retention(RetentionPolicy.RUNTIME)  // 실행 중에도 남아 있어야 리플렉션으로 읽을 수 있다 (기본값 CLASS면 읽을 수 없음)
public @interface Controller {
}
