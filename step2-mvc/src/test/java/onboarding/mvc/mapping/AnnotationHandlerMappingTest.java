package onboarding.mvc.mapping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import onboarding.http.HttpHeaders;
import onboarding.http.HttpMethod;
import onboarding.http.HttpRequest;
import onboarding.http.HttpStatus;
import onboarding.mvc.ResponseStatusException;
import onboarding.mvc.annotation.RequestMapping;
import org.junit.jupiter.api.Test;

class AnnotationHandlerMappingTest {

    // 테스트용 컨트롤러. 스캔 없이 객체를 직접 넘긴다
    static class SampleController {
        @RequestMapping("/items/new")
        public String newForm() {
            return "new";
        }

        @RequestMapping("/items/{id}")
        public String show() {
            return "show";
        }

        @RequestMapping(value = "/items", method = HttpMethod.POST)
        public String create() {
            return "create";
        }
    }

    static class DuplicateController {
        @RequestMapping("/a")
        public String one() {
            return "";
        }

        @RequestMapping("/a")
        public String two() {
            return "";
        }
    }

    private final AnnotationHandlerMapping mapping = new AnnotationHandlerMapping(List.of(new SampleController()));

    @Test
    void 구체적인_경로가_경로_변수보다_우선한다() {
        HandlerExecution handler = (HandlerExecution) mapping.getHandler(request(HttpMethod.GET, "/items/new"));

        assertThat(handler.method().getName()).isEqualTo("newForm");
    }

    @Test
    void 경로_변수_매칭() {
        HandlerExecution handler = (HandlerExecution) mapping.getHandler(request(HttpMethod.GET, "/items/7"));

        assertThat(handler.method().getName()).isEqualTo("show");
    }

    @Test
    void 경로는_맞고_메서드가_다르면_405() {
        assertThatThrownBy(() -> mapping.getHandler(request(HttpMethod.GET, "/items")))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.status()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED));
    }

    @Test
    void 모르는_경로면_null() {
        assertThat(mapping.getHandler(request(HttpMethod.GET, "/nope"))).isNull();
    }

    @Test
    void 중복_매핑이면_시작할_때_실패한다() {
        assertThatThrownBy(() -> new AnnotationHandlerMapping(List.of(new DuplicateController())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("중복 매핑");
    }

    private HttpRequest request(HttpMethod method, String path) {
        return new HttpRequest(method, path, "HTTP/1.1", new HttpHeaders(), Map.of(), Map.of(), new byte[0]);
    }
}
