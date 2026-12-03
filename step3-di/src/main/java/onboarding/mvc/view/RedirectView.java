package onboarding.mvc.view;

import java.util.Map;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;

/** 302 리다이렉트 응답을 만드는 뷰. */
public class RedirectView implements View {

    private final String url;

    public RedirectView(String url) {
        this.url = url;
    }

    @Override
    public HttpResponse render(Map<String, Object> model, HttpRequest request) {
        return HttpResponse.redirect(url);
    }
}
