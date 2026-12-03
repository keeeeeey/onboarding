package onboarding.app.user;

/**
 * 회원 정보를 응답으로 내보낼 때 쓰는 객체(DTO).
 * User를 그대로 내보내면 비밀번호까지 노출되므로 필요한 값만 골라 담는다.
 * Spring은 Jackson으로 record를 JSON으로 바꾼다 (단계 2에서 직접 만든 Json과 같은 역할).
 */
public record UserResponse(String userId, String name) {

    public static UserResponse from(User user) {
        return new UserResponse(user.userId(), user.name());
    }
}
