package onboarding.http;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * 요청 헤더 모음. HTTP 헤더 이름은 대소문자를 구분하지 않으므로 소문자로 바꿔 저장한다.
 */
public class HttpHeaders {

    // 헤더 이름(소문자) → 값. LinkedHashMap은 넣은 순서를 유지한다
    private final Map<String, String> values = new LinkedHashMap<>();

    /** 헤더 하나를 추가한다. 같은 이름이 또 오면 쉼표로 이어 붙인다 (HTTP 규칙). */
    public void add(String name, String value) {
        // Locale.ROOT: 실행 환경의 언어 설정과 상관없이 같은 규칙으로 소문자 변환
        // merge: 키가 없으면 value를 넣고, 있으면 기존 값과 합친 결과를 넣는다
        values.merge(name.toLowerCase(Locale.ROOT), value, (old, added) -> old + ", " + added);
    }

    /** 헤더 값을 찾는다. 없을 수 있으므로 null 대신 Optional로 돌려준다. */
    public Optional<String> get(String name) {
        return Optional.ofNullable(values.get(name.toLowerCase(Locale.ROOT)));
    }

    /** 바디 바이트 수. 헤더가 없으면 바디가 없는 것으로 보고 0. */
    public int contentLength() {
        try {
            return get("Content-Length").map(String::trim).map(Integer::parseInt).orElse(0);
        } catch (NumberFormatException e) {
            // 숫자가 아닌 값이 오면 잘못된 요청
            throw new MalformedRequestException("Content-Length 값이 숫자가 아닙니다");
        }
    }

    /** 전체 헤더를 읽기 전용 Map으로 돌려준다. */
    public Map<String, String> asMap() {
        return Collections.unmodifiableMap(values);
    }
}
