package onboarding.mvc.mapping;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * "/articles/{id}" 같은 경로 패턴.
 * 경로를 "/"로 나눈 조각(세그먼트) 단위로 비교한다.
 *
 *   패턴 /articles/{id}  ↔  경로 /articles/3   → 일치, {id=3}
 *   패턴 /articles/{id}  ↔  경로 /articles/3/x → 불일치 (조각 수가 다름)
 */
public class PathPattern {

    private final String pattern;     // 원래 문자열 (예: /articles/{id})
    private final String[] segments;  // ["articles", "{id}"]
    private final int variableCount;  // {변수} 개수. 적을수록 구체적인 패턴

    public PathPattern(String pattern) {
        this.pattern = pattern;
        this.segments = split(pattern);
        this.variableCount = (int) Arrays.stream(segments).filter(PathPattern::isVariable).count();
    }

    /** 경로가 패턴과 맞으면 경로 변수 값을, 아니면 빈 Optional을 돌려준다. */
    public Optional<Map<String, String>> match(String path) {
        String[] pathSegments = split(path);
        if (pathSegments.length != segments.length) {
            return Optional.empty();  // 조각 수가 다르면 불일치
        }
        Map<String, String> variables = new LinkedHashMap<>();
        for (int i = 0; i < segments.length; i++) {
            if (isVariable(segments[i])) {
                // {id} → id 이름으로 실제 값을 저장
                String name = segments[i].substring(1, segments[i].length() - 1);
                variables.put(name, pathSegments[i]);
            } else if (!segments[i].equals(pathSegments[i])) {
                return Optional.empty();  // 고정된 조각이 다르면 불일치
            }
        }
        return Optional.of(variables);
    }

    public boolean matches(String path) {
        return match(path).isPresent();
    }

    /**
     * 변수 개수. /articles/new 와 /articles/{id} 가 둘 다 /articles/new 에 맞을 때,
     * 변수가 적은 쪽(더 구체적인 /articles/new)을 고르기 위해 쓴다.
     */
    public int variableCount() {
        return variableCount;
    }

    // "/a/b/" → ["a", "b"]. 앞뒤 슬래시와 빈 조각은 무시한다
    private static String[] split(String path) {
        return Arrays.stream(path.split("/")).filter(s -> !s.isEmpty()).toArray(String[]::new);
    }

    private static boolean isVariable(String segment) {
        return segment.startsWith("{") && segment.endsWith("}");
    }

    @Override
    public String toString() {
        return pattern;
    }
}
