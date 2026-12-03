package onboarding.app.article;

import java.util.Optional;
import onboarding.app.user.LoginUserFinder;
import onboarding.app.user.User;
import onboarding.handler.Handler;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;

/** POST /articles — 글쓰기. 로그인한 회원만 쓸 수 있다. */
public class ArticleCreateHandler implements Handler {

    private final ArticleService articleService;
    private final LoginUserFinder loginUserFinder;

    public ArticleCreateHandler(ArticleService articleService, LoginUserFinder loginUserFinder) {
        this.articleService = articleService;
        this.loginUserFinder = loginUserFinder;
    }

    @Override
    public HttpResponse handle(HttpRequest request) {
        // 로그인 확인. 단계 1에서는 로그인이 필요한 핸들러마다 이 코드를 반복해야 한다
        // (단계 2에서 인터셉터 한곳으로 모은다)
        Optional<User> loginUser = loginUserFinder.find(request);
        if (loginUser.isEmpty()) {
            return HttpResponse.text(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다");
        }
        try {
            Article article = articleService.write(
                    request.parameter("title").orElse(null),
                    request.parameter("content").orElse(null),
                    loginUser.get());
            // 작성한 글로 이동
            return HttpResponse.redirect("/articles?id=" + article.id());
        } catch (IllegalArgumentException e) {
            return HttpResponse.text(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
