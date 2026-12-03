package onboarding.app.user;

import onboarding.handler.Handler;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;

/** POST /users — 회원가입 폼 처리. 성공하면 로그인 화면으로 보낸다. */
public class SignUpHandler implements Handler {

    private final UserService userService;

    public SignUpHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public HttpResponse handle(HttpRequest request) {
        try {
            // 폼 필드를 꺼낸다. 없으면 null을 넘겨 서비스에서 검증하게 한다
            userService.signUp(
                    request.parameter("userId").orElse(null),
                    request.parameter("password").orElse(null),
                    request.parameter("name").orElse(null));
            // 폼 전송(POST) 후에는 리다이렉트한다. 새로고침해도 다시 가입 요청이 가지 않는다 (PRG 패턴)
            return HttpResponse.redirect("/login");
        } catch (IllegalArgumentException e) {
            // 입력 오류나 아이디 중복 → 400
            return HttpResponse.text(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
