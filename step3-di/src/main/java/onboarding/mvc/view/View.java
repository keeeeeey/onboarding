package onboarding.mvc.view;

import java.util.Map;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;

/**
 * 모델을 실제 응답으로 바꾸는 방법 (HTML, JSON, 리다이렉트 등).
 * 컨트롤러는 "무엇을 보여줄지"만 정하고, "어떻게 보여줄지"는 뷰가 정한다.
 */
@FunctionalInterface
public interface View {
    HttpResponse render(Map<String, Object> model, HttpRequest request);
}
