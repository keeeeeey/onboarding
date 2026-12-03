package onboarding.app.home;

import onboarding.app.user.User;
import onboarding.app.web.LoginUser;
import onboarding.mvc.annotation.Controller;
import onboarding.mvc.annotation.RequestMapping;
import onboarding.mvc.view.ModelAndView;

/** 메인 화면. */
@Controller
public class HomeController {

    // method를 생략하면 GET
    @RequestMapping("/")
    public ModelAndView index(@LoginUser User user) {
        String message = user == null ? "로그인하지 않았습니다" : user.name() + "님, 환영합니다";
        // templates/index.html의 ${loginMessage} 자리에 message가 들어간다
        return new ModelAndView("index").addObject("loginMessage", message);
    }
}
