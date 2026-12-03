package onboarding.app.user;

import java.util.Optional;

/**
 * 회원 저장소. 인터페이스로 두면 메모리 저장소를 나중에 DB 저장소로 바꿔 끼울 수 있다.
 * (Spring 컨테이너가 이 인터페이스의 구현체를 찾아 주입한다. 단계 3에서 직접 만든 것과 같은 동작)
 */
public interface UserRepository {

    /** 같은 아이디가 없을 때만 저장한다. 저장했으면 true, 이미 있으면 false. */
    boolean saveIfAbsent(User user);

    /** 아이디로 회원을 찾는다. */
    Optional<User> findById(String userId);
}
