package onboarding.app.user;

import onboarding.app.web.LoginRequired;
import onboarding.app.web.LoginUser;
import onboarding.http.HttpMethod;
import onboarding.mvc.annotation.Controller;
import onboarding.mvc.annotation.RequestMapping;
import onboarding.mvc.annotation.ResponseBody;

/** 회원가입과 내 정보. */
@Controller
public class UserController {

    private final UserService userService;

    // 단계 2에서는 AppBeans.userService()로 직접 꺼냈다.
    // 단계 3에서는 생성자로 받는다. DI 컨테이너가 UserService 빈을 찾아 이 생성자를 호출해 준다.
    // 덕분에 컨트롤러는 UserService을(를) 어디서 어떻게 만드는지 몰라도 되고, 테스트에서는 가짜 객체를 넣을 수 있다.
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** 회원가입 화면. 문자열을 돌려주면 뷰 이름 → templates/users/signup.html */
    @RequestMapping("/users/signup")
    public String signUpForm() {
        return "users/signup";
    }

    /** 회원가입 처리. 입력 오류는 서비스가 IllegalArgumentException을 던지고 AppExceptionResolver가 400으로 바꾼다. */
    @RequestMapping(value = "/users", method = HttpMethod.POST)
    public String signUp(SignUpForm form) {
        userService.signUp(form.userId(), form.password(), form.name());
        return "redirect:/login";   // RedirectView → 302
    }

    /** 내 정보 (JSON). @LoginRequired 덕분에 user는 항상 null이 아니다. */
    @LoginRequired
    @ResponseBody
    @RequestMapping("/users/me")
    public UserResponse me(@LoginUser User user) {
        return UserResponse.from(user);   // JsonView가 record를 JSON으로 바꾼다
    }
}
