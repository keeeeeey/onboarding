package onboarding;

import onboarding.app.article.ArticleCreateHandler;
import onboarding.app.article.ArticleReadHandler;
import onboarding.app.article.ArticleService;
import onboarding.app.article.MemoryArticleRepository;
import onboarding.app.user.LoginHandler;
import onboarding.app.user.LoginUserFinder;
import onboarding.app.user.LogoutHandler;
import onboarding.app.user.MemoryUserRepository;
import onboarding.app.user.MyInfoHandler;
import onboarding.app.user.SignUpHandler;
import onboarding.app.user.UserService;
import onboarding.handler.RequestDispatcher;
import onboarding.handler.StaticResourceHandler;
import onboarding.http.HttpMethod;
import onboarding.server.HttpServer;
import onboarding.session.SessionManager;

/**
 * 프로그램의 시작점.
 *
 * 단계 1에는 DI 컨테이너가 없으므로 필요한 객체를 모두 여기서 직접 new로 만들고
 * 생성자로 서로 연결한다. 이 "조립 코드"가 단계 3에서 DI 컨테이너로 바뀐다.
 */
public class Application {

    // 포트를 지정하지 않았을 때 쓸 기본 포트
    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) throws Exception {
        // 실행 인자가 있으면 그 값을 포트로, 없으면 기본 포트를 쓴다
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;

        // 조립한 디스패처를 서버에 넘겨 실행한다.
        // start()는 연결을 받는 스레드를 띄우고 바로 반환하며, 그 스레드 덕분에 프로그램은 계속 실행된다
        new HttpServer(port, createDispatcher()).start();
    }

    /**
     * 애플리케이션 객체를 모두 만들고 경로별 핸들러를 등록한 디스패처를 돌려준다.
     * 테스트에서도 같은 구성으로 서버를 띄우기 위해 별도 메서드로 뺐다.
     */
    public static RequestDispatcher createDispatcher() {
        // 1. 저장소와 서비스 (도메인 계층)
        //    같은 UserService를 여러 핸들러가 공유해야 하므로 한 번만 만들어 넘긴다
        UserService userService = new UserService(new MemoryUserRepository());
        ArticleService articleService = new ArticleService(new MemoryArticleRepository());

        // 2. 세션 관리자와, 세션에서 로그인 사용자를 꺼내는 도우미
        SessionManager sessionManager = new SessionManager();
        LoginUserFinder loginUserFinder = new LoginUserFinder(sessionManager);

        // 3. 등록되지 않은 경로는 정적 파일(src/main/resources/static)로 처리한다
        RequestDispatcher dispatcher = new RequestDispatcher(new StaticResourceHandler("static"));

        // 4. (메서드, 경로) → 핸들러 등록. 단계 2에서는 애노테이션 스캔이 이 일을 대신한다
        dispatcher.register(HttpMethod.POST, "/users", new SignUpHandler(userService));
        dispatcher.register(HttpMethod.GET, "/users/me", new MyInfoHandler(loginUserFinder));
        dispatcher.register(HttpMethod.POST, "/login", new LoginHandler(userService, sessionManager));
        dispatcher.register(HttpMethod.POST, "/logout", new LogoutHandler(sessionManager));
        dispatcher.register(HttpMethod.GET, "/articles", new ArticleReadHandler(articleService));
        dispatcher.register(HttpMethod.POST, "/articles", new ArticleCreateHandler(articleService, loginUserFinder));

        return dispatcher;
    }
}
