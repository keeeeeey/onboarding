package onboarding.mvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 쿼리스트링이나 폼 바디의 값을 메서드 파라미터로 받는다.
 * 예: list(@RequestParam("page") int page)
 */
@Target(ElementType.PARAMETER)  // 메서드 파라미터에 붙인다
@Retention(RetentionPolicy.RUNTIME)
public @interface RequestParam {

    /** 파라미터 이름. 비워 두면 자바 파라미터 이름을 쓴다 (-parameters 컴파일 옵션 필요). */
    String value() default "";

    /** 필수 여부. true인데 값이 없으면 400. */
    boolean required() default true;
}
