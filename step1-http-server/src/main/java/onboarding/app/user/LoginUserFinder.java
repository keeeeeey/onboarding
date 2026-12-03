package onboarding.app.user;

import java.util.Optional;
import onboarding.http.HttpRequest;
import onboarding.session.SessionManager;

/**
 * 요청의 세션에서 로그인한 회원을 꺼낸다.
 * 여러 핸들러가 "로그인했는지" 확인해야 해서 한곳으로 모았다.
 * (단계 2에서는 @LoginUser 파라미터와 인터셉터로 바뀐다)
 */
public class LoginUserFinder {

    // 세션에 로그인 회원을 저장할 때 쓰는 키
    public static final String SESSION_KEY = "loginUser";

    private final SessionManager sessionManager;

    public LoginUserFinder(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    /** 로그인했으면 회원을, 아니면 빈 Optional을 돌려준다. */
    public Optional<User> find(HttpRequest request) {
        return sessionManager.find(request)                                  // 쿠키 → 세션
                .flatMap(session -> session.getAttribute(SESSION_KEY, User.class));  // 세션 → 회원
    }
}
