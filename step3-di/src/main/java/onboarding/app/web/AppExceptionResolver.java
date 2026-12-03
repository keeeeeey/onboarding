package onboarding.app.web;

import onboarding.di.annotation.Component;
import java.util.Optional;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;
import onboarding.mvc.ExceptionResolver;

/**
 * 애플리케이션의 예외 → 응답 규칙.
 * 서비스는 입력이 잘못되면 IllegalArgumentException을 던지므로, 이를 400으로 바꾼다.
 * 덕분에 컨트롤러마다 try-catch를 쓰지 않아도 된다.
 * (Spring의 @ControllerAdvice + @ExceptionHandler에 해당)
 */
@Component  // getBeansOfType(ExceptionResolver.class)로 등록된다
public class AppExceptionResolver implements ExceptionResolver {

    @Override
    public Optional<HttpResponse> resolve(Exception exception) {
        if (exception instanceof IllegalArgumentException) {
            return Optional.of(HttpResponse.text(HttpStatus.BAD_REQUEST, exception.getMessage()));
        }
        return Optional.empty();  // 모르는 예외는 다음 규칙(프레임워크 기본 처리)으로
    }
}
