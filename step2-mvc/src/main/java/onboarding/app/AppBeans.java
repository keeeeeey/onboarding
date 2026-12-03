package onboarding.app;

import onboarding.app.article.ArticleService;
import onboarding.app.article.MemoryArticleRepository;
import onboarding.app.user.MemoryUserRepository;
import onboarding.app.user.UserService;

/**
 * 단계 2 전용: 여러 컨트롤러가 함께 쓸 서비스 객체를 한 번만 만들어 보관하는 곳.
 *
 * 왜 필요한가?
 * 컨트롤러는 프레임워크가 기본 생성자로 만든다. 그래서 컨트롤러마다 new UserService(...)를 하면
 * UserController와 LoginController가 서로 다른 저장소를 갖게 되어, 가입한 회원으로 로그인할 수 없다.
 *
 * 이 클래스의 문제점 (= 단계 3에서 DI 컨테이너가 해결할 것):
 * - 컨트롤러가 AppBeans라는 구체 클래스에 직접 의존한다
 * - 테스트에서 가짜 서비스로 바꿔 끼우기 어렵다
 * - 객체가 늘어날수록 이 클래스에 조립 코드가 계속 쌓인다
 */
public final class AppBeans {

    // static final: 클래스가 처음 쓰일 때 한 번만 만들어지고, 모두가 같은 객체를 공유한다
    private static final UserService USER_SERVICE = new UserService(new MemoryUserRepository());
    private static final ArticleService ARTICLE_SERVICE = new ArticleService(new MemoryArticleRepository());

    private AppBeans() {
    }

    public static UserService userService() {
        return USER_SERVICE;
    }

    public static ArticleService articleService() {
        return ARTICLE_SERVICE;
    }
}
