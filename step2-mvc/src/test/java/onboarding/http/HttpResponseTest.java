package onboarding.http;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class HttpResponseTest {

    @Test
    void HTTP_형식으로_쓴다() throws IOException {
        HttpResponse response = HttpResponse.text(HttpStatus.OK, "안녕").cookie("SESSIONID", "abc");

        String written = write(response);

        // 상태 라인으로 시작하고, 빈 줄 뒤에 바디가 온다
        assertThat(written).startsWith("HTTP/1.1 200 OK\r\n");
        assertThat(written).contains("Set-Cookie: SESSIONID=abc; Path=/; HttpOnly\r\n");
        // "안녕"은 UTF-8로 6바이트
        assertThat(written).contains("Content-Length: 6\r\n");
        assertThat(written).endsWith("\r\n\r\n안녕");
    }

    @Test
    void 리다이렉트는_Location_헤더를_갖는다() {
        HttpResponse response = HttpResponse.redirect("/login");

        assertThat(response.status()).isEqualTo(HttpStatus.FOUND);
        assertThat(response.headers()).containsEntry("Location", "/login");
    }

    @Test
    void JSON으로_직렬화한다() {
        Object value = Map.of("items", List.of(1, "a\"b"));

        assertThat(Json.write(value)).isEqualTo("{\"items\":[1,\"a\\\"b\"]}");
    }

    record Sample(long id, String name) {
    }

    @Test
    void record를_JSON으로_직렬화한다() {
        // 단계 2에서 추가된 기능: 리플렉션으로 record 필드를 읽는다
        assertThat(Json.write(List.of(new Sample(1, "a")))).isEqualTo("[{\"id\":1,\"name\":\"a\"}]");
    }

    private String write(HttpResponse response) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();  // 소켓 대신 메모리에 쓴다
        response.writeTo(out);
        return out.toString(StandardCharsets.UTF_8);
    }
}
