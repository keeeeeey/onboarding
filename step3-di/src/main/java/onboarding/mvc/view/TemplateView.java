package onboarding.mvc.view;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;

/**
 * HTML 템플릿 파일의 ${이름} 자리를 모델 값으로 바꿔 응답한다.
 * 예: <p>${loginMessage}</p> + model {loginMessage=김온보님} → <p>김온보님</p>
 *
 * 아주 단순한 템플릿 엔진이다. 반복문, 조건문은 지원하지 않는다.
 * (실무에서는 Thymeleaf, Mustache 같은 템플릿 엔진을 쓴다)
 */
public class TemplateView implements View {

    // ${영문·숫자·밑줄} 을 찾는 정규식. 괄호 안 부분(그룹 1)이 모델 키다
    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{(\\w+)}");

    private final String resourcePath;

    public TemplateView(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    @Override
    public HttpResponse render(Map<String, Object> model, HttpRequest request) {
        String template = load();
        Matcher matcher = PLACEHOLDER.matcher(template);
        // 찾은 자리마다 모델 값으로 바꾼다. 값이 없으면 빈 문자열
        String html = matcher.replaceAll(match -> {
            Object value = model.get(match.group(1));
            // HTML 이스케이프: 사용자가 입력한 값에 <script>가 있어도 실행되지 않게 한다 (XSS 방지)
            // quoteReplacement: 값에 $나 \가 있어도 replaceAll이 특수 문자로 해석하지 않게 한다
            return Matcher.quoteReplacement(escapeHtml(value == null ? "" : String.valueOf(value)));
        });
        return HttpResponse.html(HttpStatus.OK, html);
    }

    // 클래스패스에서 템플릿 파일을 읽는다
    private String load() {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (in == null) {
                // 컨트롤러가 없는 뷰 이름을 돌려준 것 → 개발자 실수이므로 500
                throw new IllegalStateException("템플릿이 없습니다: " + resourcePath);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")   // &를 가장 먼저 바꿔야 아래에서 만든 &lt; 등이 다시 바뀌지 않는다
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
