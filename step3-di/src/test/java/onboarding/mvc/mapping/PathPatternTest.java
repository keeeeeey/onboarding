package onboarding.mvc.mapping;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

class PathPatternTest {

    @Test
    void 경로_변수를_추출한다() {
        PathPattern pattern = new PathPattern("/articles/{id}");

        assertThat(pattern.match("/articles/3")).contains(Map.of("id", "3"));
    }

    @Test
    void 조각_수나_고정_부분이_다르면_불일치() {
        PathPattern pattern = new PathPattern("/articles/{id}");

        assertThat(pattern.matches("/articles/3/comments")).isFalse();
        assertThat(pattern.matches("/users/3")).isFalse();
        assertThat(pattern.matches("/articles")).isFalse();
    }

    @Test
    void 루트_경로() {
        assertThat(new PathPattern("/").matches("/")).isTrue();
    }
}
