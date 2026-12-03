package onboarding.mvc.view;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 컨트롤러 실행 결과: 화면에 넘길 데이터(model) + 어떤 화면으로 보여줄지(뷰 이름 또는 View 객체).
 */
public class ModelAndView {

    private final String viewName;  // 예: "index", "redirect:/login"
    private final View view;        // 뷰 이름 대신 View 객체를 직접 줄 수도 있다
    private final Map<String, Object> model = new LinkedHashMap<>();

    /** 뷰 이름으로 만든다. ViewResolver가 이름을 View로 바꾼다. */
    public ModelAndView(String viewName) {
        this.viewName = viewName;
        this.view = null;
    }

    /** View 객체로 만든다. ViewResolver를 거치지 않는다. */
    public ModelAndView(View view) {
        this.viewName = null;
        this.view = view;
    }

    /** 모델에 값을 추가하고 자기 자신을 돌려준다. */
    public ModelAndView addObject(String name, Object value) {
        model.put(name, value);
        return this;
    }

    public String viewName() {
        return viewName;
    }

    public View view() {
        return view;
    }

    public Map<String, Object> model() {
        return model;
    }
}
