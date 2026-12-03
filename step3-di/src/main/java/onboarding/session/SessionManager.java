package onboarding.session;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import onboarding.http.HttpRequest;

/**
 * 세션 ID → 세션을 보관한다.
 * 여러 연결(스레드)이 동시에 접근하므로 ConcurrentHashMap을 쓴다.
 */
public class SessionManager {

    // 세션 ID를 담는 쿠키 이름 (Tomcat은 JSESSIONID)
    public static final String COOKIE_NAME = "SESSIONID";
    // 마지막 사용 후 30분이 지나면 만료
    private static final Duration TIMEOUT = Duration.ofMinutes(30);

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    /** 새 세션을 만든다. ID는 추측하기 어려운 UUID를 쓴다 (순번이면 남의 세션을 쉽게 훔칠 수 있다). */
    public Session create() {
        Session session = new Session(UUID.randomUUID().toString());
        sessions.put(session.id(), session);
        return session;
    }

    /** 요청의 쿠키에 담긴 세션 ID로 세션을 찾는다. 없거나 만료됐으면 빈 Optional. */
    public Optional<Session> find(HttpRequest request) {
        return request.cookie(COOKIE_NAME).flatMap(this::find);
    }

    /** 세션 ID로 세션을 찾는다. */
    public Optional<Session> find(String id) {
        Session session = sessions.get(id);
        if (session == null) {
            return Optional.empty();
        }
        if (!session.isUsable(TIMEOUT)) {
            sessions.remove(id);           // 만료되었거나 무효화된 세션은 정리한다
            return Optional.empty();
        }
        session.touch();                   // 사용했으니 만료 시간 연장
        return Optional.of(session);
    }
}
