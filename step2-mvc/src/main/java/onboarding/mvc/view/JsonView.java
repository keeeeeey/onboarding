package onboarding.mvc.view;

import java.util.Map;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;

/**
 * 값을 JSON 응답으로 쓰는 뷰. @ResponseBody 메서드의 반환값에 쓰인다.
 * (Spring에서는 HttpMessageConverter가 Jackson으로 이 일을 한다)
 */
public class JsonView implements View {

    private final Object value;

    public JsonView(Object value) {
        this.value = value;
    }

    @Override
    public HttpResponse render(Map<String, Object> model, HttpRequest request) {
        return HttpResponse.json(HttpStatus.OK, value);
    }
}
