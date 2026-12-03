package onboarding.di;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import onboarding.di.exception.BeanCreationException;
import onboarding.di.exception.CircularDependencyException;
import onboarding.di.exception.NoSuchBeanException;
import onboarding.di.exception.NoUniqueBeanException;
import onboarding.di.fixture.normal.GreetingController;
import onboarding.di.fixture.normal.GreetingRepository;
import onboarding.di.fixture.normal.GreetingService;
import onboarding.di.fixture.normal.MemoryGreetingRepository;
import onboarding.di.fixture.normal.NotABean;
import org.junit.jupiter.api.Test;

/**
 * 상황별로 패키지를 나눠 두고(fixture.*), 그 패키지만 스캔해서 컨테이너 동작을 확인한다.
 */
class ApplicationContextTest {

    private static final String FIXTURE = "onboarding.di.fixture.";

    @Test
    void 생성자_주입으로_의존성_체인을_연결한다() {
        ApplicationContext context = new ApplicationContext(FIXTURE + "normal");

        GreetingController controller = context.getBean(GreetingController.class);

        // Controller → Service → Repository 가 모두 주입되어 있다
        assertThat(controller.service()).isNotNull();
        assertThat(controller.service().repository().find()).isEqualTo("hello");
    }

    @Test
    void 같은_타입은_하나만_만든다_싱글톤() {
        ApplicationContext context = new ApplicationContext(FIXTURE + "normal");

        // 직접 꺼낸 서비스와 컨트롤러에 주입된 서비스가 같은 객체다
        assertThat(context.getBean(GreetingService.class))
                .isSameAs(context.getBean(GreetingController.class).service());
    }

    @Test
    void 인터페이스로_요청하면_구현체를_준다() {
        ApplicationContext context = new ApplicationContext(FIXTURE + "normal");

        assertThat(context.getBean(GreetingRepository.class)).isInstanceOf(MemoryGreetingRepository.class);
    }

    @Test
    void 애노테이션이_없는_클래스는_빈이_아니다() {
        ApplicationContext context = new ApplicationContext(FIXTURE + "normal");

        assertThatThrownBy(() -> context.getBean(NotABean.class)).isInstanceOf(NoSuchBeanException.class);
    }

    @Test
    void 구현체가_없으면_NoSuchBeanException() {
        assertThatThrownBy(() -> new ApplicationContext(FIXTURE + "missing"))
                .isInstanceOf(NoSuchBeanException.class)
                .hasMessageContaining("Missing");
    }

    @Test
    void 구현체가_둘이면_NoUniqueBeanException() {
        assertThatThrownBy(() -> new ApplicationContext(FIXTURE + "duplicate"))
                .isInstanceOf(NoUniqueBeanException.class)
                .hasMessageContaining("CardPayment")
                .hasMessageContaining("CashPayment");
    }

    @Test
    void 순환_참조는_경로와_함께_알려준다() {
        assertThatThrownBy(() -> new ApplicationContext(FIXTURE + "cycle"))
                .isInstanceOf(CircularDependencyException.class)
                // 어느 클래스부터 시작하든 세 클래스가 모두 경로에 보인다
                .hasMessageContaining("CycleA")
                .hasMessageContaining("CycleB")
                .hasMessageContaining("CycleC");
    }

    @Test
    void 생성자가_여럿인데_Autowired가_없으면_실패() {
        assertThatThrownBy(() -> new ApplicationContext(FIXTURE + "ambiguous"))
                .isInstanceOf(BeanCreationException.class)
                .hasMessageContaining("@Autowired");
    }
}
