package onboarding.app.article;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import onboarding.app.user.User;

/** 게시글 관련 업무 규칙. */
@Service
public class ArticleService {

    private static final int MAX_TITLE_LENGTH = 100;

    private final ArticleRepository articleRepository;

    public ArticleService(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    /** 글쓰기. 제목·내용이 비었거나 제목이 너무 길면 IllegalArgumentException. */
    public Article write(String title, String content, User author) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("제목을 입력해 주세요");
        }
        if (title.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("제목은 " + MAX_TITLE_LENGTH + "자 이하로 입력해 주세요");
        }
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("내용을 입력해 주세요");
        }
        // id는 저장소가 정하므로 null로 넘긴다
        Article article = new Article(null, title.trim(), content, author.userId(), author.name(), LocalDateTime.now());
        return articleRepository.save(article);
    }

    public List<Article> findAll() {
        return articleRepository.findAll();
    }

    public Optional<Article> findById(long id) {
        return articleRepository.findById(id);
    }
}
