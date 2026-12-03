package onboarding.mvc;

import onboarding.http.HttpStatus;

/**
 * 원하는 상태 코드로 응답하고 싶을 때 컨트롤러에서 던지는 예외.
 * DispatcherServlet이 잡아서 이 상태 코드와 메시지로 응답한다.
 * 예: throw new ResponseStatusException(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다");
 */
public class ResponseStatusException extends RuntimeException {

    private final HttpStatus status;

    public ResponseStatusException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}
