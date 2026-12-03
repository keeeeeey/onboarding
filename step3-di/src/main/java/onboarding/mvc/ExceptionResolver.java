package onboarding.mvc;

import java.util.Optional;
import onboarding.http.HttpResponse;

/**
 * 컨트롤러에서 발생한 예외를 응답으로 바꾸는 규칙.
 * 애플리케이션이 자기 예외를 어떤 상태 코드로 바꿀지 프레임워크에 알려줄 때 쓴다.
 * (Spring의 @ExceptionHandler, HandlerExceptionResolver에 해당)
 */
public interface ExceptionResolver {

    /** 처리할 수 있는 예외면 응답을, 아니면 빈 Optional을 돌려준다 (다음 리졸버에게 넘어감). */
    Optional<HttpResponse> resolve(Exception exception);
}
