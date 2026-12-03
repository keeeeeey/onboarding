package onboarding.app.user;

import onboarding.handler.Handler;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;

/** GET /users/me — 로그인한 회원 정보를 JSON으로 돌려준다. 로그인 상태 확인용. */
public class MyInfoHandler implements Handler {

    private final LoginUserFinder loginUserFinder;

    public MyInfoHandler(LoginUserFinder loginUserFinder) {
        this.loginUserFinder = loginUserFinder;
    }

    @Override
    public HttpResponse handle(HttpRequest request) {
        return loginUserFinder.find(request)
                .map(user -> HttpResponse.json(HttpStatus.OK, UserResponse.from(user).toMap()))
                .orElseGet(() -> HttpResponse.text(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다"));
    }
}
