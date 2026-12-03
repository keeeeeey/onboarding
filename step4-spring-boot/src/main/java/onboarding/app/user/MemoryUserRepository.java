package onboarding.app.user;

import org.springframework.stereotype.Repository;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** 메모리(Map)에 저장하는 회원 저장소. 서버를 끄면 데이터가 사라진다. */
@Repository  // 빈으로 등록. UserRepository를 요청하면 이 클래스가 주입된다
public class MemoryUserRepository implements UserRepository {

    // 여러 요청 스레드가 동시에 쓰므로 스레드 안전한 Map을 쓴다
    private final Map<String, User> users = new ConcurrentHashMap<>();

    @Override
    public boolean saveIfAbsent(User user) {
        // putIfAbsent는 "확인 후 저장"을 한 번에(원자적으로) 처리한다.
        // containsKey로 확인한 뒤 put하면 두 요청이 동시에 같은 아이디로 가입할 수 있다
        return users.putIfAbsent(user.userId(), user) == null;
    }

    @Override
    public Optional<User> findById(String userId) {
        return Optional.ofNullable(users.get(userId));
    }
}
