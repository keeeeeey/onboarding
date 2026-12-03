package onboarding.app.user;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import onboarding.app.web.SessionKeys;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

/** 로그인과 로그아웃. */
@Controller
public class LoginController {

    private final UserService userService;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 로그인 화면.
     *
     * 주의: WebMvcConfigurer.addViewControllers("/login")로 등록하면 GET /login이 405가 된다.
     * Spring은 @PostMapping("/login")이 있는 RequestMappingHandlerMapping을 먼저 검사하는데,
     * 경로는 맞고 메서드만 다르면 다음 매핑(뷰 컨트롤러)으로 넘기지 않고 바로 405를 응답하기 때문이다.
     * 단계 2의 AnnotationHandlerMapping도 똑같이 동작한다. 그래서 같은 컨트롤러에 GET 메서드를 둔다.
     */
    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(LoginForm form, HttpServletRequest request) {
        User user = userService.login(form.userId(), form.password())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다"));

        // 세션 고정 공격 방지: 기존 세션을 버리고 새로 만든다 (단계 2의 RequestContext.renewSession)
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        // getSession(true): 새 세션을 만든다. Tomcat이 Set-Cookie: SESSIONID=... 를 자동으로 붙인다
        HttpSession session = request.getSession(true);
        session.setAttribute(SessionKeys.LOGIN_USER, user);
        return "redirect:/";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();  // 서버에서 세션 삭제. 이후 같은 쿠키로 와도 로그인 상태가 아니다
        }
        return "redirect:/";
    }
}
