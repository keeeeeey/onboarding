package onboarding.mvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import onboarding.http.HttpMethod;

/**
 * 이 메서드가 처리할 요청의 경로와 메서드.
 * 예: @RequestMapping(value = "/articles/{id}", method = HttpMethod.GET)
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequestMapping {

    /** 경로. {이름} 부분은 경로 변수가 된다. 애노테이션 속성 이름이 value면 @RequestMapping("/a")처럼 생략할 수 있다. */
    String value();

    /** HTTP 메서드. 생략하면 GET. */
    HttpMethod method() default HttpMethod.GET;
}
