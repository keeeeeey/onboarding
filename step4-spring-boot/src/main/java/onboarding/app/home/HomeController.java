package onboarding.app.home;

import onboarding.app.user.User;
import onboarding.app.web.LoginUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** 메인 화면. */
@Controller
public class HomeController {

    // @GetMapping("/") = 단계 2의 @RequestMapping("/") (method 기본값 GET)
    @GetMapping("/")
    public String index(@LoginUser User user, Model model) {
        String message = user == null ? "로그인하지 않았습니다" : user.name() + "님, 환영합니다";
        // Model: 단계 2의 ModelAndView.addObject와 같다. 뷰 이름은 반환값으로 따로 준다
        model.addAttribute("loginMessage", message);
        return "index";  // Thymeleaf가 templates/index.html을 렌더링한다
    }
}
