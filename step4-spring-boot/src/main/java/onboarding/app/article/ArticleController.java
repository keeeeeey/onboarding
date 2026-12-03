package onboarding.app.article;

import java.util.List;
import onboarding.app.user.User;
import onboarding.app.web.LoginRequired;
import onboarding.app.web.LoginUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

/** 게시글. 단계 2·3의 ArticleController와 거의 같다 (애노테이션 이름만 Spring 것). */
@Controller
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @ResponseBody
    @GetMapping("/articles")
    public List<ArticleResponse> list() {
        return articleService.findAll().stream().map(ArticleResponse::from).toList();
    }

    /** /articles/{id}보다 구체적인 경로라 먼저 매칭된다 (Spring도 단계 2처럼 구체적인 패턴을 우선한다). */
    @LoginRequired
    @GetMapping("/articles/new")
    public String newForm() {
        return "articles/new";
    }

    /** "abc"처럼 숫자가 아닌 id는 Spring이 400으로 응답한다 (단계 2의 TypeConverter 역할). */
    @ResponseBody
    @GetMapping("/articles/{id}")
    public ArticleResponse show(@PathVariable long id) {
        return articleService.findById(id)
                .map(ArticleResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다"));
    }

    @LoginRequired
    @PostMapping("/articles")
    public String create(ArticleForm form, @LoginUser User user) {
        Article article = articleService.write(form.title(), form.content(), user);
        return "redirect:/articles/" + article.id();
    }
}
