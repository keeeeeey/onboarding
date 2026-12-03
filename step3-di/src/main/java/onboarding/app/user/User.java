package onboarding.app.user;

/**
 * 회원. 도메인 객체는 HTTP나 프레임워크 클래스에 의존하지 않게 만든다.
 * 그래야 단계 4(Spring Boot)까지 거의 그대로 가져갈 수 있다.
 *
 * 주의: 학습용이라 비밀번호를 그대로 저장한다. 실제 서비스에서는 BCrypt 등으로 해시해서 저장해야 한다.
 */
public record User(String userId, String password, String name) {

    /** 입력한 비밀번호가 맞는지 확인한다. */
    public boolean matchesPassword(String rawPassword) {
        return password.equals(rawPassword);
    }
}
