package onboarding.handler;

import java.util.HashMap;
import java.util.Map;
import onboarding.http.HttpMethod;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;

/**
 * (메서드, 경로)로 핸들러를 찾는다. 등록되지 않은 경로는 정적 파일로 넘긴다.
 * 단계 2의 DispatcherServlet + HandlerMapping으로 발전할 클래스다.
 */
public class RequestDispatcher {

    // (메서드, 경로) → 핸들러
    private final Map<RouteKey, Handler> routes = new HashMap<>();
    // 등록된 경로가 없을 때 처리할 핸들러 (정적 파일)
    private final Handler fallback;

    public RequestDispatcher(Handler fallback) {
        this.fallback = fallback;
    }

    /** 메서드와 경로에 핸들러를 연결한다. 서버 시작 전에 호출한다. */
    public void register(HttpMethod method, String path, Handler handler) {
        // 같은 경로를 두 번 등록하는 실수를 시작할 때 바로 알 수 있게 한다
        if (routes.putIfAbsent(new RouteKey(method, path), handler) != null) {
            throw new IllegalStateException("이미 등록된 경로: " + method + " " + path);
        }
    }

    /** 요청에 맞는 핸들러를 실행하고 응답을 돌려준다. */
    public HttpResponse dispatch(HttpRequest request) {
        // 1. 정확히 일치하는 (메서드, 경로)가 있으면 그 핸들러로 처리
        Handler handler = routes.get(new RouteKey(request.method(), request.path()));
        if (handler != null) {
            return handler.handle(request);
        }

        // 2. 경로는 등록되어 있는데 메서드가 다르면 405.
        //    단, GET은 같은 경로의 폼 화면(정적 파일, 예: GET /login → login.html)일 수 있으므로 정적 파일로 넘긴다
        if (request.method() != HttpMethod.GET && isRegisteredPath(request.path())) {
            return HttpResponse.text(HttpStatus.METHOD_NOT_ALLOWED, "허용되지 않은 메서드입니다");
        }

        // 3. 나머지는 정적 파일로
        return fallback.handle(request);
    }

    // 메서드와 상관없이 이 경로가 하나라도 등록되어 있는지
    private boolean isRegisteredPath(String path) {
        return routes.keySet().stream().anyMatch(key -> key.path().equals(path));
    }

    // Map의 키로 쓰는 (메서드, 경로) 쌍. record는 값이 같으면 같은 키로 취급된다 (equals, hashCode 자동 생성)
    private record RouteKey(HttpMethod method, String path) {
    }
}
