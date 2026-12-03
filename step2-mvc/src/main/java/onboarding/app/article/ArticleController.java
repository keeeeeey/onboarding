package onboarding.app.article;

import java.util.List;
import onboarding.app.AppBeans;
import onboarding.app.user.User;
import onboarding.app.web.LoginRequired;
import onboarding.app.web.LoginUser;
import onboarding.http.HttpMethod;
import onboarding.http.HttpStatus;
import onboarding.mvc.ResponseStatusException;
import onboarding.mvc.annotation.Controller;
import onboarding.mvc.annotation.PathVariable;
import onboarding.mvc.annotation.RequestMapping;
import onboarding.mvc.annotation.ResponseBody;

/** 게시글. 단계 1의 ArticleReadHandler, ArticleCreateHandler를 하나의 컨트롤러로 모았다. */
@Controller
public class ArticleController {

    private final ArticleService articleService = AppBeans.articleService();

    /** 목록 (JSON). */
    @ResponseBody
    @RequestMapping("/articles")
    public List<ArticleResponse> list() {
        return articleService.findAll().stream().map(ArticleResponse::from).toList();
    }

    /** 글쓰기 화면. /articles/{id}보다 구체적인 경로라 먼저 매칭된다 (PathPattern.variableCount). */
    @LoginRequired
    @RequestMapping("/articles/new")
    public String newForm() {
        return "articles/new";
    }

    /** 한 건 (JSON). 단계 1의 ?id=1 대신 경로 변수를 쓴다. */
    @ResponseBody
    @RequestMapping("/articles/{id}")
    public ArticleResponse show(@PathVariable long id) {
        return articleService.findById(id)
                .map(ArticleResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다"));
    }

    /** 글쓰기 처리. 로그인 확인은 인터셉터가 대신 해 준다. */
    @LoginRequired
    @RequestMapping(value = "/articles", method = HttpMethod.POST)
    public String create(ArticleForm form, @LoginUser User user) {
        Article article = articleService.write(form.title(), form.content(), user);
        return "redirect:/articles/" + article.id();
    }
}
