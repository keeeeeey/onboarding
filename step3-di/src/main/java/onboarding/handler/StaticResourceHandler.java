package onboarding.handler;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Map;
import onboarding.http.HttpMethod;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;

/**
 * 클래스패스의 정적 파일(src/main/resources/static)을 응답한다.
 * 예: GET /css/style.css → static/css/style.css
 *     GET /login         → static/login.html (확장자가 없으면 .html을 붙여 찾는다)
 */
public class StaticResourceHandler implements Handler {

    // 확장자 → Content-Type. 브라우저는 이 값으로 파일을 어떻게 보여줄지 정한다
    private static final Map<String, String> CONTENT_TYPES = Map.of(
            "html", "text/html; charset=utf-8",
            "css", "text/css; charset=utf-8",
            "js", "text/javascript; charset=utf-8",
            "json", "application/json; charset=utf-8",
            "png", "image/png",
            "svg", "image/svg+xml",
            "ico", "image/x-icon"
    );

    private final String baseDirectory;  // 클래스패스 안의 폴더 이름 (예: "static")

    public StaticResourceHandler(String baseDirectory) {
        this.baseDirectory = baseDirectory;
    }

    @Override
    public HttpResponse handle(HttpRequest request) {
        // 정적 파일은 읽기만 하므로 GET만 허용
        if (request.method() != HttpMethod.GET) {
            return HttpResponse.text(HttpStatus.NOT_FOUND, "페이지를 찾을 수 없습니다");
        }
        // "/../secret" 같은 요청으로 static 폴더 밖의 파일을 읽지 못하게 막는다
        if (request.path().contains("..")) {
            return HttpResponse.text(HttpStatus.BAD_REQUEST, "잘못된 경로입니다");
        }

        String path = resolvePath(request.path());
        // 클래스패스에서 파일을 연다. 빌드하면 resources 폴더 내용이 클래스패스에 들어간다
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(baseDirectory + path)) {
            if (in == null) {
                return HttpResponse.text(HttpStatus.NOT_FOUND, "페이지를 찾을 수 없습니다");
            }
            return new HttpResponse(HttpStatus.OK, in.readAllBytes()).header("Content-Type", contentTypeOf(path));
        } catch (IOException e) {
            // Handler.handle은 체크 예외를 던질 수 없으므로 언체크 예외로 감싼다 → 500 응답
            throw new UncheckedIOException(e);
        }
    }

    // "/" → "/index.html", "/login" → "/login.html", "/css/a.css" → 그대로
    private String resolvePath(String path) {
        if (path.equals("/")) {
            return "/index.html";
        }
        String lastSegment = path.substring(path.lastIndexOf('/') + 1);
        return lastSegment.contains(".") ? path : path + ".html";
    }

    // 확장자로 Content-Type을 정한다. 모르는 확장자는 "그냥 바이트"를 뜻하는 기본 타입
    private String contentTypeOf(String path) {
        String extension = path.substring(path.lastIndexOf('.') + 1);
        return CONTENT_TYPES.getOrDefault(extension, "application/octet-stream");
    }
}
