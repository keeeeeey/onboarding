package onboarding.di.fixture.missing;

import onboarding.di.annotation.Component;

/** 구현체가 없는 인터페이스를 요구한다 → NoSuchBeanException */
@Component
public class Needy {
    public interface Missing {
    }

    public Needy(Missing missing) {
    }
}
