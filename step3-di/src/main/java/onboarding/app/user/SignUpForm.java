package onboarding.app.user;

/**
 * 회원가입 폼 값. 컨트롤러 파라미터로 받으면 RecordArgumentResolver가
 * 요청 파라미터 userId, password, name으로 이 객체를 만들어 준다.
 */
public record SignUpForm(String userId, String password, String name) {
}
