package onboarding.di.exception;

/** 요청한 타입의 빈이 하나도 없다. 예: 인터페이스의 구현체에 @Component를 빠뜨림 */
public class NoSuchBeanException extends BeanException {
    public NoSuchBeanException(Class<?> type) {
        super("타입에 맞는 빈이 없습니다: " + type.getName());
    }
}
