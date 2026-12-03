package onboarding.http;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

/**
 * 파싱이 끝난 HTTP 요청 하나. record는 값을 담는 불변 클래스를 짧게 쓰는 문법이다.
 * 괄호 안의 필드, 생성자, 접근 메서드(method(), path() 등)가 자동으로 만들어진다.
 *
 * 예: "POST /users?debug=1" + 바디 "userId=kim" 이라면
 *     path=/users, parameters={debug=1, userId=kim}
 */
public record HttpRequest(
        HttpMethod method,                // 요청 메서드
        String path,                      // ? 앞의 경로
        String version,                   // HTTP 버전 (보통 HTTP/1.1)
        HttpHeaders headers,              // 헤더 모음
        Map<String, String> parameters,   // 쿼리스트링 + 폼 바디를 합친 파라미터
        Map<String, String> cookies,      // Cookie 헤더를 이름 → 값으로 나눈 것
        byte[] body                       // 바디 원본 바이트
) {

    /** 헤더 값 조회. */
    public Optional<String> header(String name) {
        return headers.get(name);
    }

    /** 파라미터 하나 조회. 쿼리스트링과 폼 바디 어느 쪽에 있어도 찾는다. */
    public Optional<String> parameter(String name) {
        return Optional.ofNullable(parameters.get(name));
    }

    /** 쿠키 하나 조회. */
    public Optional<String> cookie(String name) {
        return Optional.ofNullable(cookies.get(name));
    }

    /** 바디를 UTF-8 문자열로 바꿔 돌려준다. */
    public String bodyAsString() {
        return new String(body, StandardCharsets.UTF_8);
    }
}
