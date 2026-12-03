package onboarding.app.user;

import onboarding.app.web.LoginRequired;
import onboarding.app.web.LoginUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/** 회원가입과 내 정보. */
@Controller
public class UserController {

    private final UserService userService;

    // 생성자가 하나면 @Autowired 없이 주입된다 (단계 3에서 직접 만든 규칙과 같다)
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** 회원가입 화면. 문자열을 돌려주면 뷰 이름 → Thymeleaf가 templates/users/signup.html을 렌더링 */
    @GetMapping("/users/signup")
    public String signUpForm() {
        return "users/signup";
    }

    /** 회원가입. SignUpForm(record)은 폼 값으로 만들어진다. 입력 오류는 GlobalExceptionHandler가 400으로 */
    @PostMapping("/users")
    public String signUp(SignUpForm form) {
        userService.signUp(form.userId(), form.password(), form.name());
        return "redirect:/login";
    }

    /** 내 정보 (JSON). Jackson이 record를 JSON으로 바꾼다. */
    @LoginRequired
    @ResponseBody
    @GetMapping("/users/me")
    public UserResponse me(@LoginUser User user) {
        return UserResponse.from(user);
    }
}
