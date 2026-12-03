package onboarding;

import java.util.List;
import onboarding.app.web.AppExceptionResolver;
import onboarding.app.web.LoginCheckInterceptor;
import onboarding.app.web.LoginUserArgumentResolver;
import onboarding.handler.StaticResourceHandler;
import onboarding.mvc.DispatcherServlet;
import onboarding.mvc.adapter.AnnotationHandlerAdapter;
import onboarding.mvc.adapter.LegacyHandlerAdapter;
import onboarding.mvc.mapping.AnnotationHandlerMapping;
import onboarding.mvc.mapping.ResourceHandlerMapping;
import onboarding.mvc.view.ViewResolver;
import onboarding.server.HttpServer;
import onboarding.session.SessionManager;

/**
 * 프로그램의 시작점.
 *
 * 단계 1과 달리 경로마다 핸들러를 직접 등록하지 않는다.
 * 프레임워크 구성 요소만 조립하면, 컨트롤러는 애노테이션 스캔으로 자동 등록된다.
 */
public class Application {

    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        new HttpServer(port, createDispatcherServlet()).start();
    }

    /** 프레임워크 구성 요소를 조립한다. 테스트에서도 같은 구성으로 서버를 띄우기 위해 메서드로 분리했다. */
    public static DispatcherServlet createDispatcherServlet() {
        return new DispatcherServlet(
                // 1. 핸들러 매핑: 컨트롤러가 먼저, 정적 파일이 마지막
                List.of(AnnotationHandlerMapping.scan("onboarding.app"),
                        new ResourceHandlerMapping(new StaticResourceHandler("static"))),
                // 2. 핸들러 어댑터: 애노테이션 메서드용 + 단계 1 Handler용
                List.of(new AnnotationHandlerAdapter(List.of(new LoginUserArgumentResolver())),
                        new LegacyHandlerAdapter()),
                // 3. 인터셉터
                List.of(new LoginCheckInterceptor()),
                // 4. 예외 처리 규칙
                List.of(new AppExceptionResolver()),
                // 5. 뷰 이름 → src/main/resources/templates/{이름}.html
                new ViewResolver("templates"),
                // 6. 세션 저장소
                new SessionManager());
    }
}
