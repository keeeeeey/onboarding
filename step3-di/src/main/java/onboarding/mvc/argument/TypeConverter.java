package onboarding.mvc.argument;

import java.util.Set;
import onboarding.http.HttpStatus;
import onboarding.mvc.ResponseStatusException;

/**
 * 요청에서 온 문자열을 파라미터 타입(int, long 등)으로 바꾼다.
 * HTTP로 오는 값은 모두 문자열이기 때문에 필요하다.
 */
public final class TypeConverter {

    // 문자열 하나로 바꿀 수 있는 "단순 타입" 목록
    private static final Set<Class<?>> SIMPLE_TYPES = Set.of(
            String.class, int.class, Integer.class, long.class, Long.class, boolean.class, Boolean.class);

    private TypeConverter() {
    }

    public static boolean isSimpleType(Class<?> type) {
        return SIMPLE_TYPES.contains(type);
    }

    /**
     * @param value 요청에서 온 문자열 (없으면 null)
     * @param name  오류 메시지에 쓸 파라미터 이름
     */
    public static Object convert(String value, Class<?> type, String name) {
        if (value == null) {
            if (type.isPrimitive()) {
                // int 같은 기본 타입에는 null을 넣을 수 없다
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "필수 값이 없습니다: " + name);
            }
            return null;
        }
        try {
            if (type == String.class) {
                return value;
            }
            if (type == int.class || type == Integer.class) {
                return Integer.parseInt(value);
            }
            if (type == long.class || type == Long.class) {
                return Long.parseLong(value);
            }
            if (type == boolean.class || type == Boolean.class) {
                return Boolean.parseBoolean(value);
            }
        } catch (NumberFormatException e) {
            // "abc"를 숫자로 바꾸려는 경우 → 클라이언트 잘못이므로 400
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " 값이 올바르지 않습니다: " + value);
        }
        throw new IllegalStateException("지원하지 않는 타입: " + type);
    }
}
