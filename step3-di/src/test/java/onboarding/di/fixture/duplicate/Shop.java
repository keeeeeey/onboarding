package onboarding.di.fixture.duplicate;

import onboarding.di.annotation.Component;

/** Payment 구현체가 둘이라 어느 것을 넣을지 알 수 없다 → NoUniqueBeanException */
@Component
public class Shop {
    public Shop(Payment payment) {
    }
}
