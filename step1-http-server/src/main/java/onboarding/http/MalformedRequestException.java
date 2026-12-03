package onboarding.http;

/**
 * 형식이 잘못된 요청을 뜻하는 예외. ConnectionHandler에서 400 응답으로 바뀐다.
 * RuntimeException(언체크 예외)이라 메서드마다 throws를 적지 않아도 된다.
 */
public class MalformedRequestException extends RuntimeException {
    public MalformedRequestException(String message) {
        super(message);  // 메시지는 e.getMessage()로 꺼낼 수 있다
    }
}
