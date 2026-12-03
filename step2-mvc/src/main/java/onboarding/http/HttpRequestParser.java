package onboarding.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * InputStream에서 HTTP 요청 하나를 읽어 HttpRequest로 만든다.
 *
 * 들어오는 요청의 모양 (각 줄 끝은 \r\n):
 *
 *   POST /users?debug=1 HTTP/1.1          ← 요청 라인
 *   Host: localhost:8080                  ← 헤더 (빈 줄까지)
 *   Content-Type: application/x-www-form-urlencoded
 *   Content-Length: 10
 *                                         ← 빈 줄 = 헤더 끝
 *   userId=kim                            ← 바디 (Content-Length 바이트만큼)
 *
 * Content-Length는 글자 수가 아니라 바이트 수이므로, 글자 단위로 읽는 Reader 대신
 * 바이트 스트림에서 직접 줄을 읽는다.
 */
public class HttpRequestParser {

    private static final int MAX_LINE_LENGTH = 8 * 1024;          // 한 줄 최대 8KB
    private static final int MAX_BODY_LENGTH = 1024 * 1024;       // 바디 최대 1MB
    private static final String FORM_CONTENT_TYPE = "application/x-www-form-urlencoded";

    public HttpRequest parse(InputStream in) throws IOException {
        // 1. 요청 라인 읽기
        String requestLine = readLine(in);
        if (requestLine == null || requestLine.isBlank()) {
            throw new MalformedRequestException("요청 라인이 비어 있습니다");
        }

        // "GET /users?name=kim HTTP/1.1" → ["GET", "/users?name=kim", "HTTP/1.1"]
        String[] parts = requestLine.split(" ");
        if (parts.length != 3) {
            throw new MalformedRequestException("요청 라인 형식 오류: " + requestLine);
        }
        HttpMethod method = HttpMethod.from(parts[0]);
        String target = parts[1];
        String version = parts[2];

        // 2. 경로와 쿼리스트링 분리
        Map<String, String> parameters = new LinkedHashMap<>();
        String path = target;
        int queryStart = target.indexOf('?');  // ?가 없으면 -1
        if (queryStart >= 0) {
            path = target.substring(0, queryStart);                 // ? 앞은 경로
            parameters.putAll(parseQuery(target.substring(queryStart + 1)));  // ? 뒤는 파라미터
        }

        // 3. 헤더 읽기
        HttpHeaders headers = readHeaders(in);

        // 4. 바디 읽기
        int contentLength = headers.contentLength();
        if (contentLength > MAX_BODY_LENGTH) {
            throw new MalformedRequestException("바디가 너무 큽니다");
        }
        byte[] body = in.readNBytes(contentLength);  // 정확히 contentLength 바이트를 읽는다
        if (body.length < contentLength) {
            // 클라이언트가 약속한 길이보다 적게 보내고 연결을 끊은 경우
            throw new MalformedRequestException("바디가 Content-Length보다 짧습니다");
        }

        // 5. 폼 전송이면 바디도 파라미터로 해석한다 (같은 이름이면 바디 값이 우선)
        boolean isForm = headers.get("Content-Type").map(type -> type.startsWith(FORM_CONTENT_TYPE)).orElse(false);
        if (isForm) {
            parameters.putAll(parseQuery(new String(body, StandardCharsets.UTF_8)));
        }

        // 6. 쿠키 해석
        Map<String, String> cookies = headers.get("Cookie").map(HttpRequestParser::parseCookies).orElse(Map.of());

        // 바깥에서 수정하지 못하도록 읽기 전용으로 감싸서 넘긴다
        return new HttpRequest(method, path, version, headers,
                Collections.unmodifiableMap(parameters), cookies, body);
    }

    // "이름: 값" 형식의 헤더 줄을 빈 줄이 나올 때까지 읽는다
    private HttpHeaders readHeaders(InputStream in) throws IOException {
        HttpHeaders headers = new HttpHeaders();
        String line;
        // 스트림이 끝나거나(null) 빈 줄("")이 나오면 헤더가 끝난 것
        while ((line = readLine(in)) != null && !line.isEmpty()) {
            int colon = line.indexOf(':');  // 첫 번째 콜론 기준으로 나눈다 (값에 콜론이 있을 수 있음)
            if (colon <= 0) {
                throw new MalformedRequestException("헤더 형식 오류: " + line);
            }
            headers.add(line.substring(0, colon).trim(), line.substring(colon + 1).trim());
        }
        return headers;
    }

    /** "name=kim&age=30" → {name=kim, age=30}. URL 인코딩도 풀어준다. */
    static Map<String, String> parseQuery(String query) {
        Map<String, String> params = new LinkedHashMap<>();
        for (String pair : query.split("&")) {   // &로 쌍을 나눈다
            if (pair.isEmpty()) {
                continue;                        // "a=1&&b=2" 같은 빈 조각은 건너뜀
            }
            int eq = pair.indexOf('=');
            String key = eq >= 0 ? pair.substring(0, eq) : pair;     // = 앞
            String value = eq >= 0 ? pair.substring(eq + 1) : "";    // = 뒤 (없으면 빈 값)
            params.put(decode(key), decode(value));                  // %ED%82%A4 → 키, + → 공백
        }
        return params;
    }

    /** "a=1; b=2" → {a=1, b=2} */
    static Map<String, String> parseCookies(String header) {
        Map<String, String> cookies = new LinkedHashMap<>();
        for (String pair : header.split(";")) {  // 쿠키는 세미콜론으로 구분된다
            int eq = pair.indexOf('=');
            if (eq > 0) {
                cookies.put(pair.substring(0, eq).trim(), pair.substring(eq + 1).trim());
            }
        }
        return cookies;
    }

    private static String decode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            // "%ZZ"처럼 잘못된 인코딩
            throw new MalformedRequestException("URL 인코딩 오류: " + value);
        }
    }

    /** CRLF(또는 LF)로 끝나는 한 줄을 읽는다. 스트림이 끝났으면 null. */
    private String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();  // 읽은 바이트를 모아 둘 곳
        int b;
        while ((b = in.read()) != -1) {   // 1바이트씩 읽는다. -1은 스트림 끝
            if (b == '\n') {
                break;                    // 줄바꿈이면 한 줄 끝
            }
            if (b != '\r') {
                buffer.write(b);          // \r은 버리고 나머지만 모은다
            }
            if (buffer.size() > MAX_LINE_LENGTH) {
                throw new MalformedRequestException("한 줄이 너무 깁니다");
            }
        }
        if (b == -1 && buffer.size() == 0) {
            return null;                  // 아무것도 못 읽고 끝남
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
