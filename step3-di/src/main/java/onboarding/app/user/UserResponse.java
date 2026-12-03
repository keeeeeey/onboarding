package onboarding.app.user;

/**
 * 회원 정보를 응답으로 내보낼 때 쓰는 객체(DTO).
 * User를 그대로 내보내면 비밀번호까지 노출되므로 필요한 값만 골라 담는다.
 * 단계 2의 Json은 record의 필드를 리플렉션으로 읽으므로 단계 1의 toMap()이 필요 없다.
 */
public record UserResponse(String userId, String name) {

    public static UserResponse from(User user) {
        return new UserResponse(user.userId(), user.name());
    }
}
