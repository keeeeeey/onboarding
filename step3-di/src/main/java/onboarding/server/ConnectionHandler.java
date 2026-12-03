package onboarding.server;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;
import onboarding.mvc.DispatcherServlet;
import onboarding.http.HttpRequest;
import onboarding.http.HttpRequestParser;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;
import onboarding.http.MalformedRequestException;

/**
 * 연결 하나를 맡아 요청 파싱 → 처리 → 응답 쓰기를 수행한다.
 * Runnable을 구현했으므로 스레드가 run()을 실행한다.
 */
public class ConnectionHandler implements Runnable {

    private static final Logger log = Logger.getLogger(ConnectionHandler.class.getName());

    private final Socket socket;                                        // 담당할 클라이언트 연결
    private final DispatcherServlet dispatcher;                         // MVC 프레임워크의 입구 (단계 2)
    private final HttpRequestParser parser = new HttpRequestParser();   // 바이트 → HttpRequest

    public ConnectionHandler(Socket socket, DispatcherServlet dispatcher) {
        this.socket = socket;
        this.dispatcher = dispatcher;
    }

    @Override
    public void run() {
        // 요청 하나를 처리하고 연결을 닫는다 (keep-alive 미지원)
        // try-with-resources: 블록이 끝나면 out, in, socket 순서로 자동으로 닫힌다
        try (socket;
             InputStream in = socket.getInputStream();      // 클라이언트 → 서버 바이트
             OutputStream out = socket.getOutputStream()) { // 서버 → 클라이언트 바이트
            HttpResponse response = handle(in);  // 읽고 처리해서 응답 객체를 만든다
            response.writeTo(out);               // HTTP 형식 바이트로 바꿔 보낸다
        } catch (IOException e) {
            // 클라이언트가 중간에 끊는 등 입출력 문제. 이 연결만 포기하고 서버는 계속 동작한다
            log.log(Level.FINE, "연결 처리 중 입출력 오류", e);
        }
    }

    // 요청 하나를 응답 하나로 바꾼다. 예외는 알맞은 상태 코드의 응답으로 바꾼다
    private HttpResponse handle(InputStream in) throws IOException {
        try {
            HttpRequest request = parser.parse(in);   // 1. 바이트를 요청 객체로 (단계 1과 같음)
            return dispatcher.service(request);       // 2. MVC 프레임워크에 처리를 맡긴다
        } catch (MalformedRequestException e) {
            // 요청 형식 오류는 클라이언트 잘못 → 400
            return HttpResponse.text(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            // 그 밖의 예상하지 못한 예외는 서버 잘못 → 500. 서버 전체가 멈추지 않도록 응답으로 바꾼다
            log.log(Level.SEVERE, "요청 처리 중 예외", e);
            return HttpResponse.text(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다");
        }
    }
}
