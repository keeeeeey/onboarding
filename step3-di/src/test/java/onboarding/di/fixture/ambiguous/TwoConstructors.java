package onboarding.di.fixture.ambiguous;

import onboarding.di.annotation.Component;

/** 생성자가 둘인데 @Autowired가 없다 → 어느 생성자를 쓸지 알 수 없음 */
@Component
public class TwoConstructors {
    public TwoConstructors() {
    }

    public TwoConstructors(String value) {
    }
}
