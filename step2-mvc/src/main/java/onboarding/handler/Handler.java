package onboarding.handler;

import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;

/**
 * 단계 1에서 쓰던 "요청 → 응답" 핸들러 인터페이스.
 *
 * 단계 2에서는 대부분 애노테이션 컨트롤러로 바뀌었지만, 이 방식도 계속 동작한다.
 * LegacyHandlerAdapter가 이 인터페이스를 실행하는 방법을 알고 있기 때문이다.
 * (지금은 StaticResourceHandler가 이 방식으로 동작한다)
 */
@FunctionalInterface
public interface Handler {
    HttpResponse handle(HttpRequest request);
}
