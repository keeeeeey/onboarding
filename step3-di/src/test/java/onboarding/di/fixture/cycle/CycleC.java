package onboarding.di.fixture.cycle;

import onboarding.di.annotation.Component;

/** CycleC → CycleA (A → B → C → A 순환) */
@Component
public class CycleC {
    public CycleC(CycleA next) {
    }
}
