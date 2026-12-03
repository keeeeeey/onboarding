package onboarding.app.article;

import java.util.List;
import java.util.Optional;

/** 게시글 저장소. */
public interface ArticleRepository {

    /** 저장하고, id가 정해진 게시글을 돌려준다. */
    Article save(Article article);

    /** 최신 글이 먼저 오도록 전체 목록을 돌려준다. */
    List<Article> findAll();

    Optional<Article> findById(long id);
}
