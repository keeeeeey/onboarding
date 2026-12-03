package onboarding.app.web;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 로그인한 회원만 호출할 수 있는 컨트롤러 메서드라는 표시.
 * LoginCheckInterceptor가 이 애노테이션을 보고 로그인 여부를 검사한다.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LoginRequired {
}
