package onboarding.mvc;

/**
 * 컨트롤러가 실행되기 전에 공통으로 끼어드는 처리 (예: 로그인 확인).
 * 단계 1에서는 로그인이 필요한 핸들러마다 같은 확인 코드를 반복했지만,
 * 이제는 인터셉터 하나로 모을 수 있다.
 *
 * 요청을 막고 싶으면 예외(보통 ResponseStatusException)를 던진다.
 * (Spring의 preHandle은 boolean을 돌려주고 응답에 직접 쓰는 방식이다)
 */
public interface HandlerInterceptor {

    /**
     * @param handler 이 요청을 처리할 핸들러. 애노테이션 컨트롤러라면 HandlerExecution이다
     */
    void preHandle(RequestContext context, Object handler);
}
