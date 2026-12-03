package onboarding.app.article;

import java.time.format.DateTimeFormatter;

/** 게시글을 응답으로 내보낼 때 쓰는 객체(DTO). 날짜는 보기 좋은 문자열로 바꾼다. */
public record ArticleResponse(long id, String title, String content, String author, String createdAt) {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static ArticleResponse from(Article article) {
        return new ArticleResponse(article.id(), article.title(), article.content(),
                article.authorName(), article.createdAt().format(FORMAT));
    }
}
