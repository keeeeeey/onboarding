package onboarding.app.user;

import onboarding.app.AppBeans;
import onboarding.app.web.LoginRequired;
import onboarding.app.web.LoginUser;
import onboarding.http.HttpMethod;
import onboarding.mvc.annotation.Controller;
import onboarding.mvc.annotation.RequestMapping;
import onboarding.mvc.annotation.ResponseBody;

/** 회원가입과 내 정보. */
@Controller
public class UserController {

    // 단계 2: 컨트롤러는 프레임워크가 기본 생성자로 만들기 때문에 서비스를 AppBeans에서 직접 꺼낸다.
    // 단계 3: 생성자 파라미터로 받고 DI 컨테이너가 넣어준다.
    private final UserService userService = AppBeans.userService();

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
