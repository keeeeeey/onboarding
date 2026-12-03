package onboarding.app.user;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 회원 정보를 응답으로 내보낼 때 쓰는 객체(DTO).
 * User를 그대로 내보내면 비밀번호까지 노출되므로 필요한 값만 골라 담는다.
 */
public record UserResponse(String userId, String name) {

    public static UserResponse from(User user) {
        return new UserResponse(user.userId(), user.name());
    }

    /** 단계 1의 Json은 객체 필드를 자동으로 읽지 못하므로 Map으로 바꿔서 넘긴다. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();  // 순서 유지
        map.put("userId", userId);
        map.put("name", name);
        return map;
    }
}
