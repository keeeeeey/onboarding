package onboarding.di.fixture.normal;

import onboarding.di.annotation.Autowired;
import onboarding.di.annotation.Component;

/** 생성자가 둘이면 @Autowired가 붙은 생성자를 쓴다. 3단계 체인: Controller → Service → Repository */
@Component
public class GreetingController {
    private final GreetingService service;

    public GreetingController() {
        this.service = null;
    }

    @Autowired
    public GreetingController(GreetingService service) {
        this.service = service;
    }

    public GreetingService service() {
        return service;
    }
}
