package onboarding.di;

import static org.assertj.core.api.Assertions.assertThat;

import onboarding.app.user.UserController;
import onboarding.app.user.UserService;
import onboarding.di.annotation.Component;
import onboarding.di.fixture.normal.NotABean;
import org.junit.jupiter.api.Test;

class AnnotationUtilsTest {

    @Test
    void 메타_애노테이션까지_찾는다() {
        assertThat(AnnotationUtils.hasAnnotation(UserService.class, Component.class)).isTrue();      // @Service → @Component
        assertThat(AnnotationUtils.hasAnnotation(UserController.class, Component.class)).isTrue();   // @Controller → @Component
        assertThat(AnnotationUtils.hasAnnotation(NotABean.class, Component.class)).isFalse();
    }
}
