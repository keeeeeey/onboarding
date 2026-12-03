package onboarding.di;

import java.lang.annotation.Annotation;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.logging.Logger;
import onboarding.di.annotation.Component;

/**
 * DI 컨테이너의 입구. 패키지를 스캔해 빈을 모두 만들고, 필요할 때 꺼내 쓸 수 있게 한다.
 *
 *   ApplicationContext context = new ApplicationContext("onboarding.app");
 *   UserService service = context.getBean(UserService.class);
 *
 * 스캔(어떤 클래스를 빈으로 만들까)과 생성(어떻게 만들까)을 나눠서,
 * 스캔은 이 클래스가, 생성은 BeanFactory가 맡는다.
 * (Spring의 AnnotationConfigApplicationContext에 해당)
 */
public class ApplicationContext {

    private static final Logger log = Logger.getLogger(ApplicationContext.class.getName());

    private final BeanFactory beanFactory;

    /**
     * @param basePackage   스캔할 패키지 (하위 패키지 포함)
     * @param externalBeans 컨테이너 밖에서 이미 만든 객체 중 빈으로 쓰고 싶은 것
     */
    public ApplicationContext(String basePackage, Object... externalBeans) {
        List<Class<?>> candidates = ClassPathScanner.scan(basePackage).stream()
                .filter(ApplicationContext::isBeanCandidate)
                .toList();
        log.fine(() -> "빈 후보: " + candidates);

        beanFactory = new BeanFactory(candidates, List.of(externalBeans));
        beanFactory.preInstantiateSingletons();  // 시작할 때 모두 만든다
    }

    // @Component(메타 포함)가 붙은, 객체를 만들 수 있는 클래스인가?
    private static boolean isBeanCandidate(Class<?> type) {
        return !type.isInterface()
                && !type.isAnnotation()
                && !Modifier.isAbstract(type.getModifiers())
                && AnnotationUtils.hasAnnotation(type, Component.class);
    }

    public <T> T getBean(Class<T> type) {
        return beanFactory.getBean(type);
    }

    public <T> List<T> getBeansOfType(Class<T> type) {
        return beanFactory.getBeansOfType(type);
    }

    public List<Object> getBeansWithAnnotation(Class<? extends Annotation> annotation) {
        return beanFactory.getBeansWithAnnotation(annotation);
    }
}
