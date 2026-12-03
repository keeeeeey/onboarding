package onboarding.mvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 경로의 {이름} 부분을 메서드 파라미터로 받는다.
 * 예: @RequestMapping("/articles/{id}") show(@PathVariable long id)
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface PathVariable {

    /** 경로 변수 이름. 비워 두면 자바 파라미터 이름을 쓴다. */
    String value() default "";
}
