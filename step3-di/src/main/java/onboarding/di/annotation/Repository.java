package onboarding.di.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 저장소(데이터 접근 계층) 클래스. @Component와 같지만 역할을 이름으로 드러낸다.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)  // 실행 중 리플렉션으로 읽어야 하므로 RUNTIME
@Component  // 메타 애노테이션: 이 애노테이션 자체에 @Component가 붙어 있다
public @interface Repository {
}
