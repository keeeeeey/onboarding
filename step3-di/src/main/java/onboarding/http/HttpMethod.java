package onboarding.http;

/**
 * HTTP 메서드 목록.
 * enum은 정해진 값만 가질 수 있어 잘못된 값이 들어오는 것을 막아준다.
 */
public enum HttpMethod {
    GET, POST, PUT, PATCH, DELETE, HEAD, OPTIONS;

    /** 요청 라인에서 읽은 문자열(예: "GET")을 enum 값으로 바꾼다. */
    public static HttpMethod from(String value) {
        try {
            return valueOf(value);  // 이름이 정확히 같은 상수를 찾는다 (대소문자 구분)
        } catch (IllegalArgumentException e) {
            // 목록에 없는 메서드 → 잘못된 요청(400)으로 처리되도록 예외를 바꿔 던진다
            throw new MalformedRequestException("지원하지 않는 메서드: " + value);
        }
    }
}
