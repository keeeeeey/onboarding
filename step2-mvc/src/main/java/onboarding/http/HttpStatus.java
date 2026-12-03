package onboarding.http;

/**
 * 응답 상태 코드와 설명 문구. 응답 첫 줄 "HTTP/1.1 200 OK"의 "200 OK" 부분이 된다.
 */
public enum HttpStatus {
    OK(200, "OK"),                                        // 성공
    FOUND(302, "Found"),                                  // 다른 주소로 이동 (리다이렉트)
    BAD_REQUEST(400, "Bad Request"),                      // 요청이 잘못됨
    UNAUTHORIZED(401, "Unauthorized"),                    // 로그인이 필요함
    NOT_FOUND(404, "Not Found"),                          // 자원이 없음
    METHOD_NOT_ALLOWED(405, "Method Not Allowed"),        // 경로는 있지만 그 메서드는 안 됨
    INTERNAL_SERVER_ERROR(500, "Internal Server Error");  // 서버 내부 오류

    private final int code;       // 숫자 코드
    private final String reason;  // 설명 문구

    // enum 상수를 만들 때만 호출되는 생성자
    HttpStatus(int code, String reason) {
        this.code = code;
        this.reason = reason;
    }

    public int code() {
        return code;
    }

    public String reason() {
        return reason;
    }
}
