package onboarding.di.exception;

/** 빈 객체를 만드는 중에 실패했다 (사용할 생성자를 정할 수 없음, 생성자 안에서 예외 등). */
public class BeanCreationException extends BeanException {
    public BeanCreationException(String message) {
        super(message);
    }

    public BeanCreationException(String message, Throwable cause) {
        super(message, cause);
    }
}
