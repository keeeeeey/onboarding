package onboarding.app.web;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 컨트롤러 파라미터에 붙이면 로그인한 회원(User)을 넣어 준다. 로그인하지 않았으면 null.
 * 예: index(@LoginUser User user)
 *
 * Spring이 제공하는 것이 아니라 애플리케이션이 만든 애노테이션이다.
 * LoginUserArgumentResolver를 WebConfig에서 Spring MVC에 등록해서 동작하게 한다.
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface LoginUser {
}
