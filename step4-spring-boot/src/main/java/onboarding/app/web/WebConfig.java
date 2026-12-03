package onboarding.app.web;

import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC에 애플리케이션의 확장 기능을 등록한다.
 *
 * 단계 2: Application에서 DispatcherServlet을 만들 때 리졸버·인터셉터 목록을 직접 넘겼다.
 * 단계 3: 빈으로 등록하고 getBeansOfType으로 찾아 넘겼다.
 * 단계 4: Spring이 만든 DispatcherServlet 설정에 WebMvcConfigurer로 끼워 넣는다.
 */
@Configuration  // 설정 클래스. @Component를 메타 애노테이션으로 갖고 있어 스캔된다
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new LoginUserArgumentResolver());
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginCheckInterceptor());
    }
}
