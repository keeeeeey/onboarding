package onboarding.app.article;

import java.util.List;
import java.util.Map;
import onboarding.handler.Handler;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;

/**
 * GET /articles       — 목록 (JSON 배열)
 * GET /articles?id=1  — 한 건 (JSON 객체)
 *
 * 단계 1의 디스패처는 경로를 정확히 비교하므로 /articles/1 같은 경로 변수를 쓸 수 없다.
 * 그래서 쿼리스트링으로 id를 받는다. (단계 2에서 /articles/{id}로 바뀐다)
 */
public class ArticleReadHandler implements Handler {

    private final ArticleService articleService;

    public ArticleReadHandler(ArticleService articleService) {
        this.articleService = articleService;
    }

    @Override
    public HttpResponse handle(HttpRequest request) {
        return request.parameter("id")
                .map(this::showOne)            // id가 있으면 한 건
                .orElseGet(this::showAll);     // 없으면 목록
    }

    private HttpResponse showOne(String idText) {
        long id;
        try {
            id = Long.parseLong(idText);
        } catch (NumberFormatException e) {
            return HttpResponse.text(HttpStatus.BAD_REQUEST, "id는 숫자여야 합니다");
        }
        return articleService.findById(id)
                .map(article -> HttpResponse.json(HttpStatus.OK, ArticleResponse.from(article).toMap()))
                .orElseGet(() -> HttpResponse.text(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다"));
    }

    private HttpResponse showAll() {
        List<Map<String, Object>> body = articleService.findAll().stream()
                .map(article -> ArticleResponse.from(article).toMap())
                .toList();
        return HttpResponse.json(HttpStatus.OK, body);
    }
}
