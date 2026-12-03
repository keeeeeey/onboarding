package onboarding.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** 실제 소켓 없이, 문자열로 만든 요청을 파서에 넣어 결과를 확인한다. */
class HttpRequestParserTest {

    private final HttpRequestParser parser = new HttpRequestParser();

    @Test
    void 요청_라인과_쿼리스트링을_파싱한다() throws IOException {
        // 각 줄 끝의 \r 과 텍스트 블록의 줄바꿈(\n)이 합쳐져 \r\n이 된다
        // %ED%82%A4%EC%8A%A4 는 "키스"를 URL 인코딩한 값
        HttpRequest request = parse("""
                GET /users?name=%ED%82%A4%EC%8A%A4&age=30 HTTP/1.1\r
                Host: localhost:8080\r
                \r
                """);

        assertThat(request.method()).isEqualTo(HttpMethod.GET);
        assertThat(request.path()).isEqualTo("/users");
        assertThat(request.parameter("name")).contains("키스");
        assertThat(request.parameter("age")).contains("30");
        assertThat(request.version()).isEqualTo("HTTP/1.1");
    }

    @Test
    void 헤더는_대소문자를_구분하지_않는다() throws IOException {
        HttpRequest request = parse("""
                GET / HTTP/1.1\r
                Content-Type: text/plain\r
                \r
                """);

        assertThat(request.header("content-type")).contains("text/plain");
    }

    @Test
    void 폼_바디를_파라미터로_읽는다() throws IOException {
        // 한글은 UTF-8로 3바이트이므로 Content-Length는 글자 수가 아니라 바이트 수로 계산해야 한다
        String body = "title=%EC%95%88%EB%85%95&content=hi+there";
        HttpRequest request = parse("POST /articles HTTP/1.1\r\n"
                + "Content-Type: application/x-www-form-urlencoded\r\n"
                + "Content-Length: " + body.getBytes(StandardCharsets.UTF_8).length + "\r\n"
                + "\r\n"
                + body);

        assertThat(request.parameter("title")).contains("안녕");
        assertThat(request.parameter("content")).contains("hi there");  // +는 공백
    }

    @Test
    void 쿠키를_파싱한다() throws IOException {
        HttpRequest request = parse("""
                GET / HTTP/1.1\r
                Cookie: SESSIONID=abc; theme=dark\r
                \r
                """);

        assertThat(request.cookie("SESSIONID")).contains("abc");
        assertThat(request.cookie("theme")).contains("dark");
    }

    @Test
    void 요청_라인_형식이_잘못되면_예외() {
        assertThatThrownBy(() -> parse("GET /\r\n\r\n"))
                .isInstanceOf(MalformedRequestException.class);
    }

    @Test
    void 모르는_메서드면_예외() {
        assertThatThrownBy(() -> parse("BREW /coffee HTTP/1.1\r\n\r\n"))
                .isInstanceOf(MalformedRequestException.class);
    }

    private HttpRequest parse(String raw) throws IOException {
        // 문자열 → 바이트 → InputStream. 실제 서버에서는 이 InputStream이 소켓에서 온다
        return parser.parse(new ByteArrayInputStream(raw.getBytes(StandardCharsets.UTF_8)));
    }
}
