package onboarding.mvc.mapping;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import onboarding.http.HttpMethod;

/**
 * 컨트롤러 메서드 하나를 실행하는 데 필요한 정보 묶음.
 * "어떤 객체(controller)의 어떤 메서드(method)를 호출할지"를 담고 있다.
 * (Spring의 HandlerMethod에 해당)
 */
public record HandlerExecution(Object controller, Method method, HttpMethod httpMethod, PathPattern pattern) {

    /** 준비된 인자로 컨트롤러 메서드를 호출하고 반환값을 돌려준다. */
    public Object invoke(Object[] args) throws Exception {
        try {
            // 리플렉션으로 메서드 호출: controller.method(args...) 와 같다
            return method.invoke(controller, args);
        } catch (InvocationTargetException e) {
            // 컨트롤러 메서드 안에서 던진 예외는 InvocationTargetException으로 감싸져 나온다.
            // 원래 예외를 꺼내 다시 던져야 ExceptionResolver가 제대로 처리할 수 있다
            if (e.getCause() instanceof Exception cause) {
                throw cause;
            }
            throw e;
        }
    }

    @Override
    public String toString() {
        return httpMethod + " " + pattern + " → " + controller.getClass().getSimpleName() + "." + method.getName();
    }
}
