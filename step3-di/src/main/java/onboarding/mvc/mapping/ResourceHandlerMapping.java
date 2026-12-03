package onboarding.mvc.mapping;

import onboarding.handler.StaticResourceHandler;
import onboarding.http.HttpMethod;
import onboarding.http.HttpRequest;

/**
 * 컨트롤러가 처리하지 않은 GET 요청을 정적 파일 핸들러에 넘긴다.
 * 매핑 목록의 맨 마지막에 둔다.
 * (Spring의 /** → ResourceHttpRequestHandler 매핑에 해당)
 */
public class ResourceHandlerMapping implements HandlerMapping {

    private final StaticResourceHandler resourceHandler;

    public ResourceHandlerMapping(StaticResourceHandler resourceHandler) {
        this.resourceHandler = resourceHandler;
    }

    @Override
    public Object getHandler(HttpRequest request) {
        // GET이면 정적 파일 핸들러가 맡는다 (파일이 없으면 핸들러가 404를 돌려준다)
        return request.method() == HttpMethod.GET ? resourceHandler : null;
    }
}
