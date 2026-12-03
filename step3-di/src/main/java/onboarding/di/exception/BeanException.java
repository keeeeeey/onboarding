package onboarding.di.exception;

/** DI 컨테이너에서 발생하는 예외의 부모. 설정 오류라서 보통 서버가 시작할 때 발생한다. */
public class BeanException extends RuntimeException {
    public BeanException(String message) {
        super(message);
    }

    public BeanException(String message, Throwable cause) {
        super(message, cause);
    }
}
