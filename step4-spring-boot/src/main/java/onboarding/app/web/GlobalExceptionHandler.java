package onboarding.app.web;

import java.nio.charset.StandardCharsets;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;

/**
 * 모든 컨트롤러(와 인터셉터)에서 던진 예외를 응답으로 바꾼다.
 *
 * 단계 2·3의 AppExceptionResolver + DispatcherServlet.resolveException에 해당한다.
 * 응답 본문을 단계 1~3과 같은 일반 텍스트로 맞췄다.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    // 한글 텍스트 응답. charset을 적지 않으면 한글이 깨질 수 있다
    private static final MediaType TEXT_UTF8 = new MediaType("text", "plain", StandardCharsets.UTF_8);

    /** 서비스의 입력 검증 실패 → 400 */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> badRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().contentType(TEXT_UTF8).body(e.getMessage());
    }

    /** 컨트롤러·인터셉터가 원하는 상태 코드로 던진 예외 (단계 2의 ResponseStatusException과 같은 이름·역할) */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> status(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).contentType(TEXT_UTF8).body(e.getReason());
    }
}
