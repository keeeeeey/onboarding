package onboarding;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;
import onboarding.server.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * 서버를 실제로 띄우고 HTTP 요청을 보내 전체 흐름을 확인하는 테스트.
 * 단계 1과 같은 시나리오를 통과해야 한다. 달라진 점: 글 조회 경로가 /articles/{id}로 바뀌었다.
 */
class ScenarioTest {

    private static HttpServer server;
    private static HttpClient client;
    private static String baseUrl;

    @BeforeAll  // 이 클래스의 테스트들이 실행되기 전에 한 번 실행
    static void startServer() throws IOException {
        server = new HttpServer(0, Application.createDispatcherServlet());  // 0 = 빈 포트를 아무거나
        server.start();
        baseUrl = "http://localhost:" + server.port();
        client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)   // 우리 서버는 HTTP/1.1만 지원
                .cookieHandler(new CookieManager())      // 브라우저처럼 쿠키를 저장했다가 다시 보낸다
                .build();                                // 리다이렉트는 따라가지 않는다(기본값) → 302를 직접 확인
    }

    @AfterAll  // 모든 테스트가 끝난 뒤 한 번 실행
    static void stopServer() throws IOException {
        server.stop();
    }

    @Test
    void 회원가입_로그인_글쓰기_로그아웃() throws Exception {
        // 로그인 전에는 내 정보를 볼 수 없다
        assertThat(get("/users/me").statusCode()).isEqualTo(401);

        // 회원가입 → 로그인 화면으로 리다이렉트
        HttpResponse<String> signUp = postForm("/users", Map.of("userId", "kim", "password", "1234", "name", "김온보"));
        assertThat(signUp.statusCode()).isEqualTo(302);
        assertThat(signUp.headers().firstValue("Location")).contains("/login");

        // 같은 아이디로 다시 가입하면 400
        assertThat(postForm("/users", Map.of("userId", "kim", "password", "x", "name", "x")).statusCode()).isEqualTo(400);

        // 비밀번호가 틀리면 401
        assertThat(postForm("/login", Map.of("userId", "kim", "password", "wrong")).statusCode()).isEqualTo(401);

        // 로그인 성공 → 메인으로 리다이렉트 + 세션 쿠키
        HttpResponse<String> login = postForm("/login", Map.of("userId", "kim", "password", "1234"));
        assertThat(login.statusCode()).isEqualTo(302);
        assertThat(login.headers().firstValue("Set-Cookie")).hasValueSatisfying(c -> assertThat(c).startsWith("SESSIONID="));

        // 쿠키 덕분에 로그인 상태가 유지된다
        HttpResponse<String> me = get("/users/me");
        assertThat(me.statusCode()).isEqualTo(200);
        assertThat(me.body()).contains("\"userId\":\"kim\"", "\"name\":\"김온보\"");

        // 글쓰기 → 작성한 글로 리다이렉트
        HttpResponse<String> write = postForm("/articles", Map.of("title", "첫 글", "content", "안녕하세요"));
        assertThat(write.statusCode()).isEqualTo(302);
        String location = write.headers().firstValue("Location").orElseThrow();
        assertThat(location).matches("/articles/\\d+");

        // 작성한 글 조회
        HttpResponse<String> article = get(location);
        assertThat(article.statusCode()).isEqualTo(200);
        assertThat(article.body()).contains("\"title\":\"첫 글\"", "\"author\":\"김온보\"");

        // 목록에도 보인다
        assertThat(get("/articles").body()).contains("첫 글");

        // 없는 글은 404, 숫자가 아닌 id는 400
        assertThat(get("/articles/999").statusCode()).isEqualTo(404);
        assertThat(get("/articles/abc").statusCode()).isEqualTo(400);

        // 메인 화면에 로그인한 이름이 보인다 (TemplateView + @LoginUser)
        assertThat(get("/").body()).contains("김온보님, 환영합니다");

        // 로그아웃 → 다시 로그인이 필요하다
        assertThat(postForm("/logout", Map.of()).statusCode()).isEqualTo(302);
        assertThat(get("/users/me").statusCode()).isEqualTo(401);
        assertThat(postForm("/articles", Map.of("title", "t", "content", "c")).statusCode()).isEqualTo(401);
        assertThat(get("/articles/new").statusCode()).isEqualTo(401);  // 인터셉터가 막는다
        assertThat(get("/").body()).contains("로그인하지 않았습니다");
    }

    @Test
    void 화면과_정적_파일() throws Exception {
        assertThat(get("/").body()).contains("온보딩 게시판");
        assertThat(get("/login").body()).contains("<form");                       // GET /login → login.html
        assertThat(get("/css/style.css").headers().firstValue("Content-Type")).hasValueSatisfying(
                type -> assertThat(type).startsWith("text/css"));
        assertThat(get("/nope").statusCode()).isEqualTo(404);
        assertThat(postForm("/users/me", Map.of()).statusCode()).isEqualTo(405); // GET만 있는 경로에 POST
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> postForm(String path, Map<String, String> form) throws Exception {
        // {a=1, b=2} → "a=1&b=2" (값은 URL 인코딩)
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
