package onboarding.mvc;

import java.util.Optional;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.session.Session;
import onboarding.session.SessionManager;

/**
 * 요청 하나를 처리하는 동안 쓰는 정보 묶음 (요청 + 세션).
 *
 * 단계 1에서는 로그인 핸들러가 직접 Set-Cookie를 붙였다.
 * 단계 2에서는 컨트롤러가 세션만 다루고, 쿠키는 DispatcherServlet이 이 객체를 보고 알아서 붙인다.
 * (Tomcat이 HttpSession을 만들면 JSESSIONID 쿠키를 자동으로 붙이는 것과 같은 원리)
 *
 * 요청마다 새로 만들어지고 한 스레드에서만 쓰이므로 동기화가 필요 없다.
 */
public class RequestContext {

    private final HttpRequest request;
    private final SessionManager sessionManager;

    private Session existingSession;   // 요청 쿠키로 찾은 기존 세션
    private boolean sessionLookedUp;   // 기존 세션을 이미 찾아봤는지 (매번 찾지 않도록)
    private Session createdSession;    // 이 요청에서 새로 만든 세션

    public RequestContext(HttpRequest request, SessionManager sessionManager) {
        this.request = request;
        this.sessionManager = sessionManager;
    }

    public HttpRequest request() {
        return request;
    }

    /** 현재 유효한 세션. 없으면 빈 Optional (새로 만들지 않는다). */
    public Optional<Session> getSession() {
        if (createdSession != null && createdSession.isValid()) {
            return Optional.of(createdSession);
        }
        return lookupExisting().filter(Session::isValid);
    }

    /**
     * 기존 세션을 버리고 새 세션을 만든다. 로그인 직후에 쓴다.
     * 로그인 전 세션 ID를 계속 쓰면 세션 고정 공격에 당할 수 있기 때문이다.
     */
    public Session renewSession() {
        getSession().ifPresent(Session::invalidate);
        createdSession = sessionManager.create();
        return createdSession;
    }

    /**
     * 처리가 끝난 뒤 DispatcherServlet이 호출한다. 세션 변화에 맞게 쿠키를 붙인다.
     * - 기존 세션이 무효화됨(로그아웃) → 쿠키 삭제
     * - 새 세션이 생김(로그인)        → 새 세션 ID 쿠키
     */
    void applySessionCookie(HttpResponse response) {
        if (existingSession != null && !existingSession.isValid()) {
            response.expireCookie(SessionManager.COOKIE_NAME);
        }
        if (createdSession != null && createdSession.isValid()) {
            response.cookie(SessionManager.COOKIE_NAME, createdSession.id());
        }
    }

    // 쿠키로 기존 세션을 한 번만 찾는다
    private Optional<Session> lookupExisting() {
        if (!sessionLookedUp) {
            existingSession = sessionManager.find(request).orElse(null);
            sessionLookedUp = true;
        }
        return Optional.ofNullable(existingSession);
    }
}
