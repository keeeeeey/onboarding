package onboarding.mvc.mapping;

import onboarding.http.HttpRequest;

/**
 * 요청을 처리할 핸들러를 찾는다.
 * 핸들러의 타입은 정해져 있지 않다(Object). 어떻게 실행할지는 HandlerAdapter가 안다.
 */
public interface HandlerMapping {

    /** 처리할 핸들러. 이 매핑이 모르는 요청이면 null (다음 매핑에게 넘어감). */
    Object getHandler(HttpRequest request);
}
