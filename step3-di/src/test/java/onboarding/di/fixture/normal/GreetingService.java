package onboarding.di.fixture.normal;

import onboarding.di.annotation.Service;

/** @Service(메타 애노테이션)로 등록되고, 인터페이스 타입으로 주입받는다. */
@Service
public class GreetingService {
    private final GreetingRepository repository;

    public GreetingService(GreetingRepository repository) {
        this.repository = repository;
    }

    public GreetingRepository repository() {
        return repository;
    }
}
