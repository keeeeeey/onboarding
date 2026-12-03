package onboarding.app.article;

import java.time.LocalDateTime;

/**
 * 게시글. id는 저장소에 저장될 때 정해지므로 저장 전에는 null이다.
 */
public record Article(Long id, String title, String content, String authorId, String authorName,
                      LocalDateTime createdAt) {

    /** id만 바꾼 새 게시글을 돌려준다. record는 불변이라 값을 바꾸려면 새로 만들어야 한다. */
    public Article withId(long newId) {
        return new Article(newId, title, content, authorId, authorName, createdAt);
    }
}
