package onboarding;

import java.util.List;
import onboarding.di.ApplicationContext;
import onboarding.handler.StaticResourceHandler;
import onboarding.mvc.DispatcherServlet;
import onboarding.mvc.ExceptionResolver;
import onboarding.mvc.HandlerInterceptor;
import onboarding.mvc.adapter.AnnotationHandlerAdapter;
import onboarding.mvc.adapter.LegacyHandlerAdapter;
import onboarding.mvc.annotation.Controller;
import onboarding.mvc.argument.ArgumentResolver;
import onboarding.mvc.mapping.AnnotationHandlerMapping;
import onboarding.mvc.mapping.ResourceHandlerMapping;
import onboarding.mvc.view.ViewResolver;
import onboarding.server.HttpServer;
import onboarding.session.SessionManager;

/**
 * 프로그램의 시작점.
 *
 * 단계 3: 애플리케이션 객체(컨트롤러, 서비스, 저장소, 리졸버, 인터셉터)는 DI 컨테이너가 만든다.
 * 여기서는 컨테이너에서 필요한 종류의 빈을 꺼내 MVC 프레임워크에 넘기기만 한다.
 *
 * 프레임워크 구성 요소(DispatcherServlet 등)는 아직 직접 만든다.
 * Spring Boot는 이것들까지 자동 설정(auto-configuration)으로 빈을 만든다.
 */
public class Application {

    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        new HttpServer(port, createDispatcherServlet()).start();
    }

    public static DispatcherServlet createDispatcherServlet() {
        // onboarding.app 아래의 @Component(메타 포함) 클래스를 모두 찾아 만들고 의존성을 연결한다
        ApplicationContext context = new ApplicationContext("onboarding.app");

        return new DispatcherServlet(
                // @Controller 빈들로 매핑을 만든다 (단계 2: 직접 스캔하고 new로 만들었음)
                List.of(new AnnotationHandlerMapping(context.getBeansWithAnnotation(Controller.class)),
                        new ResourceHandlerMapping(new StaticResourceHandler("static"))),
                // 애플리케이션이 등록한 ArgumentResolver 빈들 (@LoginUser 등)
                List.of(new AnnotationHandlerAdapter(context.getBeansOfType(ArgumentResolver.class)),
                        new LegacyHandlerAdapter()),
                // HandlerInterceptor 빈들
                context.getBeansOfType(HandlerInterceptor.class),
                // ExceptionResolver 빈들
                context.getBeansOfType(ExceptionResolver.class),
                new ViewResolver("templates"),
                new SessionManager());
    }
}
