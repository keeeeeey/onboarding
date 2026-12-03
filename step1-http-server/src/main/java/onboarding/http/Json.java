package onboarding.http;

import java.util.Collection;
import java.util.Iterator;
import java.util.Map;

/**
 * 아주 작은 JSON 직렬화기. 단계 1은 외부 라이브러리를 쓰지 않으므로 직접 만든다.
 * 지원 타입: null, String, Number, Boolean, Map, Collection
 * (객체의 필드를 자동으로 읽는 기능은 리플렉션이 필요하므로 단계 2에서 추가한다)
 */
public final class Json {

    // 유틸리티 클래스라 객체를 만들 필요가 없으므로 생성자를 막는다
    private Json() {
    }

    /** 값을 JSON 문자열로 바꾼다. */
    public static String write(Object value) {
        StringBuilder sb = new StringBuilder();
        append(sb, value);
        return sb.toString();
    }

    // 타입에 따라 알맞은 형식으로 이어 붙인다 (Java 21 패턴 매칭 instanceof 사용)
    private static void append(StringBuilder sb, Object value) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof String s) {
            appendString(sb, s);
        } else if (value instanceof Number || value instanceof Boolean) {
            sb.append(value);                      // 숫자와 불리언은 그대로
        } else if (value instanceof Map<?, ?> map) {
            sb.append('{');
            Iterator<? extends Map.Entry<?, ?>> it = map.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<?, ?> entry = it.next();
                appendString(sb, String.valueOf(entry.getKey()));  // 키는 항상 문자열
                sb.append(':');
                append(sb, entry.getValue());                      // 값은 재귀로
                if (it.hasNext()) {
                    sb.append(',');
                }
            }
            sb.append('}');
        } else if (value instanceof Collection<?> collection) {
            sb.append('[');
            Iterator<?> it = collection.iterator();
            while (it.hasNext()) {
                append(sb, it.next());
                if (it.hasNext()) {
                    sb.append(',');
                }
            }
            sb.append(']');
        } else {
            throw new IllegalArgumentException("JSON으로 바꿀 수 없는 타입: " + value.getClass());
        }
    }

    // 문자열을 따옴표로 감싸고, 특수 문자를 이스케이프한다
    private static void appendString(StringBuilder sb, String s) {
        sb.append('"');
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));  // 그 밖의 제어 문자
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }
}
