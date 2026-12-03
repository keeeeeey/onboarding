package onboarding.app.user;

import onboarding.handler.Handler;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.session.Session;
import onboarding.session.SessionManager;

/** POST /logout — 세션을 무효화하고 쿠키를 지운다. */
public class LogoutHandler implements Handler {

    private final SessionManager sessionManager;

    public LogoutHandler(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Override
    public HttpResponse handle(HttpRequest request) {
        sessionManager.find(request).ifPresent(Session::invalidate);  // 세션이 있으면 무효화
        return HttpResponse.redirect("/").expireCookie(SessionManager.COOKIE_NAME);
    }
}
