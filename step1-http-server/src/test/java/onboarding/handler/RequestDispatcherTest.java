package onboarding.handler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import onboarding.http.HttpHeaders;
import onboarding.http.HttpMethod;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;
import org.junit.jupiter.api.Test;

class RequestDispatcherTest {

    // 정적 파일 대신 "fallback"이라고 답하는 가짜 핸들러
    private final RequestDispatcher dispatcher =
            new RequestDispatcher(request -> HttpResponse.text(HttpStatus.OK, "fallback"));

    @Test
    void 등록된_메서드와_경로면_그_핸들러가_처리한다() {
        dispatcher.register(HttpMethod.POST, "/users", request -> HttpResponse.text(HttpStatus.OK, "signup"));

        assertThat(dispatcher.dispatch(request(HttpMethod.POST, "/users")).bodyAsString()).isEqualTo("signup");
    }

    @Test
    void 경로는_있지만_메서드가_다르면_405() {
        dispatcher.register(HttpMethod.POST, "/users", request -> HttpResponse.text(HttpStatus.OK, "signup"));

        assertThat(dispatcher.dispatch(request(HttpMethod.DELETE, "/users")).status())
                .isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Test
    void 등록되지_않은_경로는_fallback으로_간다() {
        assertThat(dispatcher.dispatch(request(HttpMethod.GET, "/css/style.css")).bodyAsString()).isEqualTo("fallback");
    }

    @Test
    void 같은_경로를_두_번_등록하면_예외() {
        dispatcher.register(HttpMethod.GET, "/a", request -> null);

        assertThatThrownBy(() -> dispatcher.register(HttpMethod.GET, "/a", request -> null))
                .isInstanceOf(IllegalStateException.class);
    }

    private HttpRequest request(HttpMethod method, String path) {
        return new HttpRequest(method, path, "HTTP/1.1", new HttpHeaders(), Map.of(), Map.of(), new byte[0]);
    }
}
