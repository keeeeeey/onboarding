package onboarding.mvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 반환값을 뷰 이름이 아니라 응답 바디(JSON)로 쓴다는 표시.
 * 클래스에 붙이면 그 클래스의 모든 메서드에 적용된다.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ResponseBody {
}
