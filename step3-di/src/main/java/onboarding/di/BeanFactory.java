package onboarding.di;

import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import onboarding.di.annotation.Autowired;
import onboarding.di.exception.BeanCreationException;
import onboarding.di.exception.CircularDependencyException;
import onboarding.di.exception.NoSuchBeanException;
import onboarding.di.exception.NoUniqueBeanException;

/**
 * 빈을 실제로 만들고 보관하는 곳.
 *
 * 빈 하나를 만드는 과정 (getOrCreate):
 *   1. 이미 만들었으면(싱글톤 저장소에 있으면) 그것을 돌려준다
 *   2. 지금 만드는 중인 클래스라면 → 순환 참조
 *   3. 사용할 생성자를 고른다
 *   4. 생성자 파라미터 타입마다 getBean을 재귀 호출해 의존 객체를 먼저 만든다
 *   5. 생성자를 호출해 객체를 만들고 저장소에 넣는다
 *
 * (Spring의 DefaultListableBeanFactory에 해당)
 */
public class BeanFactory {

    // 컨테이너가 만들 수 있는 클래스 목록 (스캔 결과). LinkedHashSet은 순서를 유지한다
    private final Set<Class<?>> beanClasses = new LinkedHashSet<>();
    // 클래스 → 만들어진 객체. 클래스마다 하나만 만든다 (싱글톤)
    private final Map<Class<?>, Object> singletons = new LinkedHashMap<>();
    // 지금 만드는 중인 클래스들 (순환 참조 감지용 스택)
    private final Deque<Class<?>> creating = new ArrayDeque<>();

    /**
     * @param beanClasses   스캔으로 찾은 빈 클래스들
     * @param externalBeans 이미 만들어진 객체를 빈으로 등록하고 싶을 때 (예: 프레임워크 객체)
     */
    public BeanFactory(Collection<Class<?>> beanClasses, Collection<Object> externalBeans) {
        this.beanClasses.addAll(beanClasses);
        for (Object bean : externalBeans) {
            singletons.put(bean.getClass(), bean);
        }
    }

    /** 모든 빈을 미리 만든다. 설정 오류(구현체 없음, 순환 참조)를 시작할 때 발견하기 위해서다. */
    public void preInstantiateSingletons() {
        for (Class<?> beanClass : beanClasses) {
            getOrCreate(beanClass);
        }
    }

    /** 타입으로 빈을 꺼낸다. 인터페이스로 요청하면 구현체를 찾는다. */
    public <T> T getBean(Class<T> type) {
        Class<?> concreteClass = resolveConcreteClass(type);
        return type.cast(getOrCreate(concreteClass));  // cast: Object를 T로 안전하게 바꾼다
    }

    /** 이 타입(또는 하위 타입)인 빈을 모두 돌려준다. 예: 모든 HandlerInterceptor */
    public <T> List<T> getBeansOfType(Class<T> type) {
        return singletons.values().stream().filter(type::isInstance).map(type::cast).toList();
    }

    /** 이 애노테이션(메타 포함)이 붙은 클래스의 빈을 모두 돌려준다. 예: 모든 @Controller */
    public List<Object> getBeansWithAnnotation(Class<? extends Annotation> annotation) {
        return singletons.entrySet().stream()
                .filter(entry -> AnnotationUtils.hasAnnotation(entry.getKey(), annotation))
                .map(Map.Entry::getValue)
                .toList();
    }

    // 요청한 타입에 들어갈 수 있는 구체 클래스를 하나로 정한다
    private Class<?> resolveConcreteClass(Class<?> type) {
        // 컨테이너가 아는 모든 클래스 중에서 type에 대입할 수 있는 것 (자기 자신 또는 구현체·하위 클래스)
        Set<Class<?>> known = new LinkedHashSet<>(beanClasses);
        known.addAll(singletons.keySet());
        List<Class<?>> candidates = known.stream().filter(type::isAssignableFrom).toList();

        if (candidates.isEmpty()) {
            throw new NoSuchBeanException(type);
        }
        if (candidates.size() > 1) {
            throw new NoUniqueBeanException(type, candidates);
        }
        return candidates.get(0);
    }

    // 빈을 꺼내거나, 없으면 만든다
    private Object getOrCreate(Class<?> beanClass) {
        Object existing = singletons.get(beanClass);
        if (existing != null) {
            return existing;                       // 1. 이미 있음
        }
        if (creating.contains(beanClass)) {
            throw new CircularDependencyException(cyclePath(beanClass));  // 2. 만드는 중에 또 요청됨 = 순환
        }

        creating.addLast(beanClass);               // "만드는 중" 표시
        try {
            Constructor<?> constructor = findConstructor(beanClass);                  // 3. 생성자 선택
            Object[] args = Arrays.stream(constructor.getParameterTypes())            // 4. 의존 객체 준비 (재귀)
                    .map(this::getBean)
                    .toArray();
            Object bean = instantiate(constructor, args);                             // 5. 생성
            singletons.put(beanClass, bean);
            return bean;
        } finally {
            creating.removeLast();                 // 성공하든 실패하든 "만드는 중" 표시를 지운다
        }
    }

    // 사용할 생성자를 고른다: 하나면 그것, 여럿이면 @Autowired가 붙은 것
    private Constructor<?> findConstructor(Class<?> beanClass) {
        if (beanClass.isInterface() || Modifier.isAbstract(beanClass.getModifiers())) {
            throw new BeanCreationException("인터페이스나 추상 클래스는 만들 수 없습니다: " + beanClass.getName());
        }
        Constructor<?>[] constructors = beanClass.getDeclaredConstructors();
        Constructor<?> chosen;
        if (constructors.length == 1) {
            chosen = constructors[0];
        } else {
            List<Constructor<?>> autowired = new ArrayList<>();
            for (Constructor<?> constructor : constructors) {
                if (constructor.isAnnotationPresent(Autowired.class)) {
                    autowired.add(constructor);
                }
            }
            if (autowired.size() != 1) {
                throw new BeanCreationException("사용할 생성자를 정할 수 없습니다. 생성자 하나에만 @Autowired를 붙여 주세요: "
                        + beanClass.getName());
            }
            chosen = autowired.get(0);
        }
        chosen.setAccessible(true);  // public이 아닌 생성자도 호출할 수 있게 한다
        return chosen;
    }

    private Object instantiate(Constructor<?> constructor, Object[] args) {
        try {
            return constructor.newInstance(args);
        } catch (InvocationTargetException e) {
            // 생성자 안에서 던진 예외
            throw new BeanCreationException("빈 생성자에서 예외가 발생했습니다: "
                    + constructor.getDeclaringClass().getName(), e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new BeanCreationException("빈을 만들 수 없습니다: " + constructor.getDeclaringClass().getName(), e);
        }
    }

    // 스택 [A, B, C]에서 A가 다시 요청되면 → [A, B, C, A]
    private List<Class<?>> cyclePath(Class<?> repeated) {
        List<Class<?>> path = new ArrayList<>();
        boolean inCycle = false;
        for (Class<?> type : creating) {
            if (type == repeated) {
                inCycle = true;      // 순환이 시작되는 지점부터 담는다
            }
            if (inCycle) {
                path.add(type);
            }
        }
        path.add(repeated);
        return path;
    }
}
