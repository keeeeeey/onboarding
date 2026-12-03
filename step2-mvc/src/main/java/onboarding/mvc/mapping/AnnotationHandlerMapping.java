package onboarding.mvc.mapping;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Logger;
import onboarding.http.HttpRequest;
import onboarding.http.HttpStatus;
import onboarding.mvc.ClassScanner;
import onboarding.mvc.ResponseStatusException;
import onboarding.mvc.annotation.Controller;
import onboarding.mvc.annotation.RequestMapping;

/**
 * @Controller 객체의 @RequestMapping 메서드를 읽어 (메서드, 경로) → HandlerExecution 표를 만든다.
 * 표는 서버가 시작할 때 한 번만 만든다. 요청마다 리플렉션으로 찾으면 느리기 때문이다.
 * (Spring의 RequestMappingHandlerMapping에 해당)
 */
public class AnnotationHandlerMapping implements HandlerMapping {

    private static final Logger log = Logger.getLogger(AnnotationHandlerMapping.class.getName());

    private final List<HandlerExecution> executions = new ArrayList<>();

    /** 이미 만들어진 컨트롤러 객체들로 매핑을 만든다. */
    public AnnotationHandlerMapping(List<Object> controllers) {
        for (Object controller : controllers) {
            register(controller);
        }
        // 변수가 적은(더 구체적인) 패턴이 먼저 검사되도록 정렬한다
        executions.sort(Comparator.comparingInt(execution -> execution.pattern().variableCount()));
    }

    /**
     * 패키지를 스캔해 @Controller 클래스를 찾고, 객체를 만들어 매핑을 만든다.
     *
     * 단계 2에는 DI 컨테이너가 없어서 컨트롤러를 여기서 기본 생성자로 직접 만든다.
     * 단계 3에서는 이 메서드 대신 DI 컨테이너가 만든 컨트롤러를 생성자로 넘긴다.
     */
    public static AnnotationHandlerMapping scan(String basePackage) {
        List<Object> controllers = ClassScanner.scan(basePackage).stream()
                .filter(type -> type.isAnnotationPresent(Controller.class))  // @Controller가 붙은 클래스만
                .map(AnnotationHandlerMapping::instantiate)
                .toList();
        return new AnnotationHandlerMapping(controllers);
    }

    // 기본 생성자(파라미터 없는 생성자)로 객체를 만든다
    private static Object instantiate(Class<?> type) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            return constructor.newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("컨트롤러를 만들 수 없습니다 (기본 생성자 필요): " + type.getName(), e);
        }
    }

    // 컨트롤러 하나의 메서드를 훑어 @RequestMapping이 붙은 것을 등록한다
    private void register(Object controller) {
        // getDeclaredMethods: 이 클래스에 선언된 모든 메서드 (상속받은 것 제외)
        for (Method method : controller.getClass().getDeclaredMethods()) {
            RequestMapping mapping = method.getAnnotation(RequestMapping.class);
            if (mapping == null) {
                continue;  // 애노테이션이 없는 메서드는 건너뜀
            }
            HandlerExecution execution =
                    new HandlerExecution(controller, method, mapping.method(), new PathPattern(mapping.value()));
            checkDuplicate(execution);
            executions.add(execution);
            log.fine("매핑 등록: " + execution);
        }
    }

    // 같은 (메서드, 경로)를 두 곳에서 선언했으면 시작할 때 바로 실패시킨다
    private void checkDuplicate(HandlerExecution added) {
        for (HandlerExecution existing : executions) {
            if (existing.httpMethod() == added.httpMethod()
                    && existing.pattern().toString().equals(added.pattern().toString())) {
                throw new IllegalStateException("중복 매핑: " + existing + " / " + added);
            }
        }
    }

    @Override
    public Object getHandler(HttpRequest request) {
        boolean pathMatched = false;  // 경로는 맞았는지 (405 판단용)
        for (HandlerExecution execution : executions) {
            if (!execution.pattern().matches(request.path())) {
                continue;
            }
            pathMatched = true;
            if (execution.httpMethod() == request.method()) {
                return execution;     // 경로와 메서드가 모두 맞음
            }
        }
        if (pathMatched) {
            // 경로는 있지만 메서드가 다르다 → 405
            throw new ResponseStatusException(HttpStatus.METHOD_NOT_ALLOWED, "허용되지 않은 메서드입니다");
        }
        return null;  // 이 매핑이 모르는 경로 → 다음 매핑에게
    }

    /** 등록된 매핑 목록 (테스트·디버깅용). */
    public List<HandlerExecution> executions() {
        return List.copyOf(executions);
    }
}
