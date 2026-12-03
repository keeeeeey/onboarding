package onboarding.di.fixture.cycle;

import onboarding.di.annotation.Component;

/** CycleB → CycleC (A → B → C → A 순환) */
@Component
public class CycleB {
    public CycleB(CycleC next) {
    }
}
