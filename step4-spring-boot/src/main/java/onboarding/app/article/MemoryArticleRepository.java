package onboarding.app.article;

import org.springframework.stereotype.Repository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** 메모리에 저장하는 게시글 저장소. */
@Repository
public class MemoryArticleRepository implements ArticleRepository {

    private final Map<Long, Article> articles = new ConcurrentHashMap<>();
    // 여러 스레드가 동시에 글을 써도 id가 겹치지 않도록 원자적으로 증가하는 숫자를 쓴다
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Article save(Article article) {
        Article saved = article.withId(sequence.incrementAndGet());  // 1, 2, 3, ...
        articles.put(saved.id(), saved);
        return saved;
    }

    @Override
    public List<Article> findAll() {
        return articles.values().stream()
                .sorted(Comparator.comparing(Article::id).reversed())  // id 내림차순 = 최신순
                .toList();
    }

    @Override
    public Optional<Article> findById(long id) {
        return Optional.ofNullable(articles.get(id));
    }
}
