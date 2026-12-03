package onboarding.di.fixture.normal;

import onboarding.di.annotation.Repository;

@Repository
public class MemoryGreetingRepository implements GreetingRepository {
    @Override
    public String find() {
        return "hello";
    }
}
