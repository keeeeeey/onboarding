package onboarding.http;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 클라이언트에게 보낼 응답 하나. writeTo()가 아래 모양의 바이트를 만든다 (줄 끝은 \r\n):
 *
 *   HTTP/1.1 200 OK                       ← 상태 라인
 *   Content-Type: text/html; charset=utf-8
 *   Content-Length: 238
 *                                         ← 빈 줄
 *   <!DOCTYPE html>...                    ← 바디
 */
public class HttpResponse {

    private final HttpStatus status;                                    // 상태 코드
    private final Map<String, String> headers = new LinkedHashMap<>();  // 일반 헤더
    private final List<String> cookies = new ArrayList<>();             // Set-Cookie는 여러 개일 수 있어 따로 보관
    private final byte[] body;                                          // 바디

    public HttpResponse(HttpStatus status, byte[] body) {
        this.status = status;
        this.body = body;
    }

    /** 일반 텍스트 응답. */
    public static HttpResponse text(HttpStatus status, String text) {
        return of(status, "text/plain; charset=utf-8", text);
    }

    /** HTML 응답. */
    public static HttpResponse html(HttpStatus status, String html) {
        return of(status, "text/html; charset=utf-8", html);
    }

    /** JSON 응답. 값은 Json.write로 직렬화한다. */
    public static HttpResponse json(HttpStatus status, Object value) {
        return of(status, "application/json; charset=utf-8", Json.write(value));
    }

    /** 302 리다이렉트. 브라우저는 Location 헤더의 주소로 다시 요청한다. */
    public static HttpResponse redirect(String location) {
        return new HttpResponse(HttpStatus.FOUND, new byte[0]).header("Location", location);
    }

    // 문자열 바디와 Content-Type으로 응답을 만드는 공통 메서드
    private static HttpResponse of(HttpStatus status, String contentType, String text) {
        return new HttpResponse(status, text.getBytes(StandardCharsets.UTF_8)).header("Content-Type", contentType);
    }

    /** 헤더를 추가하고 자기 자신을 돌려준다 (메서드 체이닝). */
    public HttpResponse header(String name, String value) {
        headers.put(name, value);
        return this;
    }

    /**
     * 쿠키를 내려보낸다.
     * Path=/ : 모든 경로 요청에 쿠키가 실린다
     * HttpOnly : 자바스크립트에서 읽을 수 없어 XSS로 세션 ID를 훔치기 어렵다
     */
    public HttpResponse cookie(String name, String value) {
        cookies.add(name + "=" + value + "; Path=/; HttpOnly");
        return this;
    }

    /** 쿠키를 지운다. Max-Age=0이면 브라우저가 즉시 삭제한다. */
    public HttpResponse expireCookie(String name) {
        cookies.add(name + "=; Path=/; Max-Age=0; HttpOnly");
        return this;
    }

    /** 응답을 HTTP 형식 바이트로 만들어 보낸다. */
    public void writeTo(OutputStream out) throws IOException {
        StringBuilder head = new StringBuilder();
        // 상태 라인
        head.append("HTTP/1.1 ").append(status.code()).append(' ').append(status.reason()).append("\r\n");
        // 일반 헤더
        headers.forEach((name, value) -> head.append(name).append(": ").append(value).append("\r\n"));
        // 쿠키는 하나당 Set-Cookie 한 줄
        cookies.forEach(cookie -> head.append("Set-Cookie: ").append(cookie).append("\r\n"));
        // 바디 바이트 수. 클라이언트는 이 값만큼 바디를 읽는다
        head.append("Content-Length: ").append(body.length).append("\r\n");
        // 응답 후 연결을 닫는다고 알린다 (keep-alive 미지원)
        head.append("Connection: close\r\n");
        // 빈 줄: 헤더 끝
        head.append("\r\n");

        // 헤더는 ASCII만 허용되므로 US_ASCII로 바꾼다 (헤더 값에 한글을 넣으면 안 된다)
        out.write(head.toString().getBytes(StandardCharsets.US_ASCII));
        out.write(body);  // 바디는 이미 바이트
        out.flush();      // 버퍼에 남은 데이터를 실제로 내보낸다
    }

    public HttpStatus status() {
        return status;
    }

    public Map<String, String> headers() {
        return headers;
    }

    public List<String> cookies() {
        return cookies;
    }

    public byte[] body() {
        return body;
    }

    public String bodyAsString() {
        return new String(body, StandardCharsets.UTF_8);
    }
}
