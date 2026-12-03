package onboarding.app.user;

import onboarding.handler.Handler;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;
import onboarding.session.Session;
import onboarding.session.SessionManager;

/** POST /login — 로그인. 성공하면 세션을 만들고 세션 ID를 쿠키로 내려보낸다. */
public class LoginHandler implements Handler {

    private final UserService userService;
    private final SessionManager sessionManager;

    public LoginHandler(UserService userService, SessionManager sessionManager) {
        this.userService = userService;
        this.sessionManager = sessionManager;
    }

    @Override
    public HttpResponse handle(HttpRequest request) {
        return userService.login(
                        request.parameter("userId").orElse(null),
                        request.parameter("password").orElse(null))
                .map(this::loginSuccess)   // 회원이 있으면 성공 처리
                .orElseGet(() -> HttpResponse.text(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다"));
    }

    private HttpResponse loginSuccess(User user) {
        // 로그인할 때는 항상 새 세션을 만든다.
        // 로그인 전 세션 ID를 그대로 쓰면, 공격자가 미리 심어둔 세션 ID로 로그인 상태를 가로챌 수 있다 (세션 고정 공격)
        Session session = sessionManager.create();
        session.setAttribute(LoginUserFinder.SESSION_KEY, user);
        // 메인 화면으로 보내면서 세션 ID를 쿠키로 내려준다
        return HttpResponse.redirect("/").cookie(SessionManager.COOKIE_NAME, session.id());
    }
}
