package onboarding.di.fixture.normal;

/** 테스트용 인터페이스. 구현체(MemoryGreetingRepository)가 주입되어야 한다. */
public interface GreetingRepository {
    String find();
}
