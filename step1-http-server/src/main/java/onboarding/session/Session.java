package onboarding.session;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 서버 메모리에 보관하는 사용자별 저장 공간.
 * 브라우저는 세션 ID만 쿠키로 갖고 있고, 실제 데이터(로그인 사용자 등)는 서버에 있다.
 */
public class Session {

    private final String id;                                                     // 세션 ID (쿠키 값)
    private final Map<String, Object> attributes = new ConcurrentHashMap<>();    // 저장된 값들
    private volatile Instant lastAccessedAt = Instant.now();                     // 마지막 사용 시각
    private volatile boolean valid = true;                                       // 무효화 여부

    // volatile: 여러 스레드가 읽고 쓰는 값이 항상 최신으로 보이게 한다

    public Session(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    /** 값을 저장한다. */
    public void setAttribute(String name, Object value) {
        attributes.put(name, value);
    }

    /** 값을 꺼낸다. 원하는 타입으로 바꿔 돌려주며, 없으면 빈 Optional. */
    public <T> Optional<T> getAttribute(String name, Class<T> type) {
        return Optional.ofNullable(attributes.get(name)).map(type::cast);
    }

    /** 세션을 무효화한다 (로그아웃). 이후 SessionManager가 이 세션을 찾지 못한다. */
    public void invalidate() {
        valid = false;
        attributes.clear();
    }

    /** 유효하고, 마지막 사용 후 timeout이 지나지 않았는지. */
    boolean isUsable(Duration timeout) {
        return valid && lastAccessedAt.plus(timeout).isAfter(Instant.now());
    }

    public boolean isValid() {
        return valid;
    }

    // 요청에서 사용될 때마다 만료 시간을 늘린다
    void touch() {
        lastAccessedAt = Instant.now();
    }
}
