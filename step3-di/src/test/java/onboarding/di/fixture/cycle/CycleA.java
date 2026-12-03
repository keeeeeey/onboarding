package onboarding.di.fixture.cycle;

import onboarding.di.annotation.Component;

/** CycleA → CycleB (A → B → C → A 순환) */
@Component
public class CycleA {
    public CycleA(CycleB next) {
    }
}
