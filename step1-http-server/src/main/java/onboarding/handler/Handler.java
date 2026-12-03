package onboarding.handler;

import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;

/**
 * 요청 하나를 받아 응답 하나를 돌려주는 처리 단위.
 * 단계 2에서는 애노테이션이 붙은 컨트롤러 메서드가 이 역할을 대신한다.
 *
 * 추상 메서드가 하나뿐이라 람다로도 구현할 수 있다.
 * 예: Handler hello = request -> HttpResponse.text(HttpStatus.OK, "hello");
 */
@FunctionalInterface
public interface Handler {
    HttpResponse handle(HttpRequest request);
}
