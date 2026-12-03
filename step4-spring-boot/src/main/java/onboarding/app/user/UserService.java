package onboarding.app.user;

import org.springframework.stereotype.Service;
import java.util.Optional;

/** 회원 관련 업무 규칙(가입 검증, 로그인 확인)을 담당한다. */
@Service  // 빈으로 등록. 생성자가 하나라 @Autowired 없이 UserRepository가 주입된다
public class UserService {

    private final UserRepository userRepository;

    // 필요한 객체를 생성자로 받는다 (생성자 주입). Spring 컨테이너가 이 생성자를 호출한다 (단계 3과 같음)
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** 회원가입. 입력이 비었거나 아이디가 중복이면 IllegalArgumentException. */
    public User signUp(String userId, String password, String name) {
        requireText(userId, "아이디");
        requireText(password, "비밀번호");
        requireText(name, "이름");

        User user = new User(userId.trim(), password, name.trim());
        if (!userRepository.saveIfAbsent(user)) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다");
        }
        return user;
    }

    /** 로그인. 아이디가 있고 비밀번호가 맞으면 회원을, 아니면 빈 Optional을 돌려준다. */
    public Optional<User> login(String userId, String password) {
        if (userId == null || password == null) {
            return Optional.empty();
        }
        return userRepository.findById(userId.trim()).filter(user -> user.matchesPassword(password));
    }

    // null이거나 공백뿐이면 예외
    private static void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + "을(를) 입력해 주세요");
        }
    }
}
