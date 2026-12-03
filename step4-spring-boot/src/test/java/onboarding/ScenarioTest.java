package onboarding;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 단계 1~3과 같은 시나리오를 Spring Boot 서버에 보낸다.
 * 같은 HTTP 클라이언트 코드로 통과하면 "같은 애플리케이션"을 다시 만들었다는 뜻이다.
 *
 * RANDOM_PORT: 실제 내장 Tomcat을 빈 포트로 띄운다 (단계 1~3의 new HttpServer(0, ...)와 같음)
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ScenarioTest {

    @Value("${local.server.port}")  // Spring이 실제로 열린 포트 번호를 넣어 준다
    private int port;

    private HttpClient client;
    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port;
        client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .cookieHandler(new CookieManager())
                .build();
    }

    @Test
    void 회원가입_로그인_글쓰기_로그아웃() throws Exception {
        assertThat(get("/users/me").statusCode()).isEqualTo(401);

        HttpResponse<String> signUp = postForm("/users", Map.of("userId", "kim", "password", "1234", "name", "김온보"));
        assertThat(signUp.statusCode()).isEqualTo(302);
        assertThat(location(signUp)).isEqualTo("/login");

        assertThat(postForm("/users", Map.of("userId", "kim", "password", "x", "name", "x")).statusCode()).isEqualTo(400);
        assertThat(postForm("/login", Map.of("userId", "kim", "password", "wrong")).statusCode()).isEqualTo(401);

        HttpResponse<String> login = postForm("/login", Map.of("userId", "kim", "password", "1234"));
        assertThat(login.statusCode()).isEqualTo(302);
        // application.properties에서 쿠키 이름을 SESSIONID로 맞췄다
        assertThat(login.headers().firstValue("Set-Cookie")).hasValueSatisfying(c -> assertThat(c).startsWith("SESSIONID="));

        HttpResponse<String> me = get("/users/me");
        assertThat(me.statusCode()).isEqualTo(200);
        assertThat(me.body()).contains("\"userId\":\"kim\"", "\"name\":\"김온보\"");

        HttpResponse<String> write = postForm("/articles", Map.of("title", "첫 글", "content", "안녕하세요"));
        assertThat(write.statusCode()).isEqualTo(302);
        String location = location(write);
        assertThat(location).matches("/articles/\\d+");

        HttpResponse<String> article = get(location);
        assertThat(article.statusCode()).isEqualTo(200);
        assertThat(article.body()).contains("\"title\":\"첫 글\"", "\"author\":\"김온보\"");

        assertThat(get("/articles").body()).contains("첫 글");
        assertThat(get("/articles/999").statusCode()).isEqualTo(404);
        assertThat(get("/articles/abc").statusCode()).isEqualTo(400);
        assertThat(get("/").body()).contains("김온보님, 환영합니다");

        assertThat(postForm("/logout", Map.of()).statusCode()).isEqualTo(302);
        assertThat(get("/users/me").statusCode()).isEqualTo(401);
        assertThat(postForm("/articles", Map.of("title", "t", "content", "c")).statusCode()).isEqualTo(401);
        assertThat(get("/articles/new").statusCode()).isEqualTo(401);
        assertThat(get("/").body()).contains("로그인하지 않았습니다");
    }

    @Test
    void 화면과_정적_파일() throws Exception {
        assertThat(get("/").body()).contains("온보딩 게시판");
        assertThat(get("/login").body()).contains("<form");
        assertThat(get("/css/style.css").headers().firstValue("Content-Type")).hasValueSatisfying(
                type -> assertThat(type).startsWith("text/css"));
        assertThat(get("/nope").statusCode()).isEqualTo(404);
        assertThat(postForm("/users/me", Map.of()).statusCode()).isEqualTo(405);
    }

    // Tomcat은 상대 경로(/login)로 리다이렉트하지만, 설정에 따라 절대 경로일 수 있어 경로 부분만 비교한다
    private String location(HttpResponse<String> response) {
        return URI.create(response.headers().firstValue("Location").orElseThrow()).getPath();
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> postForm(String path, Map<String, String> form) throws Exception {
        String body = form.entrySet().stream()
                .map(e -> e.getKey() + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
