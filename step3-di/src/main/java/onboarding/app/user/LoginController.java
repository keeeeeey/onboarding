package onboarding.app.user;

import onboarding.app.web.SessionKeys;
import onboarding.http.HttpMethod;
import onboarding.http.HttpStatus;
import onboarding.mvc.RequestContext;
import onboarding.mvc.ResponseStatusException;
import onboarding.mvc.annotation.Controller;
import onboarding.mvc.annotation.RequestMapping;
import onboarding.session.Session;

/** 로그인과 로그아웃. */
@Controller
public class LoginController {

    private final UserService userService;

    // 단계 2에서는 AppBeans.userService()로 직접 꺼냈다.
    // 단계 3에서는 생성자로 받는다. DI 컨테이너가 UserService 빈을 찾아 이 생성자를 호출해 준다.
    // 덕분에 컨트롤러는 UserService을(를) 어디서 어떻게 만드는지 몰라도 되고, 테스트에서는 가짜 객체를 넣을 수 있다.
    public LoginController(UserService userService) {
        this.userService = userService;
    }

    @RequestMapping("/login")
    public String loginForm() {
        return "login";
    }

    @RequestMapping(value = "/login", method = HttpMethod.POST)
    public String login(LoginForm form, RequestContext context) {
        User user = userService.login(form.userId(), form.password())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다"));

        // 새 세션을 만들어 로그인 회원을 저장한다. 쿠키는 DispatcherServlet이 알아서 붙인다
        Session session = context.renewSession();
        session.setAttribute(SessionKeys.LOGIN_USER, user);
        return "redirect:/";
    }

    @RequestMapping(value = "/logout", method = HttpMethod.POST)
    public String logout(RequestContext context) {
        // 세션을 무효화하면 DispatcherServlet이 쿠키 삭제 헤더를 붙인다
        context.getSession().ifPresent(Session::invalidate);
        return "redirect:/";
    }
}
