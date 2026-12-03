package onboarding.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;
import onboarding.mvc.DispatcherServlet;

/**
 * 포트를 열고 연결을 받아 스레드에 넘기는 역할만 한다.
 * HTTP를 해석하는 일은 ConnectionHandler, 요청 처리는 DispatcherServlet이 담당한다.
 */
public class HttpServer {

    private static final Logger log = Logger.getLogger(HttpServer.class.getName());

    // 클라이언트가 이 시간(밀리초) 동안 아무것도 보내지 않으면 연결을 끊는다.
    // 연결만 열어 두고 요청을 보내지 않는 클라이언트가 스레드를 계속 붙잡는 것을 막는다
    private static final int READ_TIMEOUT_MILLIS = 10_000;

    // 열고 싶은 포트. 0이면 운영체제가 비어 있는 포트를 골라준다 (테스트에서 사용)
    private final int requestedPort;
    // 파싱된 요청을 처리할 프론트 컨트롤러 (단계 2에서 RequestDispatcher를 대체)
    private final DispatcherServlet dispatcher;
    // 연결마다 새 가상 스레드를 만들어 실행하는 실행기 (Java 21)
    // 가상 스레드는 OS 스레드보다 훨씬 가벼워 연결이 많아도 부담이 적다
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    // start() 이후에 정해지는 값들
    private ServerSocket serverSocket;

    public HttpServer(int requestedPort, DispatcherServlet dispatcher) {
        this.requestedPort = requestedPort;
        this.dispatcher = dispatcher;
    }

    /** 포트를 열고, 연결을 받는 전용 스레드를 띄운 뒤 바로 반환한다. */
    public void start() throws IOException {
        // 운영체제에 이 포트로 오는 연결을 받겠다고 등록한다. 이미 사용 중이면 예외
        serverSocket = new ServerSocket(requestedPort);

        // 연결을 기다리는 무한 반복은 별도 스레드에서 돌린다.
        // 일반(플랫폼) 스레드는 데몬이 아니므로 main이 끝나도 프로그램이 종료되지 않는다
        Thread acceptor = new Thread(this::acceptLoop, "http-acceptor");
        acceptor.start();

        log.info("서버 시작: http://localhost:" + port());
    }

    // 연결을 하나씩 받아 가상 스레드에 넘기는 반복문
    private void acceptLoop() {
        // 서버 소켓이 닫히기 전까지 반복
        while (!serverSocket.isClosed()) {
            try {
                // accept(): 클라이언트가 접속할 때까지 멈춰 기다린다(블로킹).
                // 접속하면 그 클라이언트와 통신할 Socket을 돌려준다
                Socket socket = serverSocket.accept();
                // 응답 없이 오래 머무는 연결을 끊기 위한 읽기 제한 시간
                socket.setSoTimeout(READ_TIMEOUT_MILLIS);
                // 연결 처리는 다른 스레드에 맡기고, 이 스레드는 곧바로 다음 연결을 받으러 간다
                executor.submit(new ConnectionHandler(socket, dispatcher));
            } catch (IOException e) {
                // stop()으로 소켓을 닫으면 accept()가 예외를 던진다. 이때는 정상 종료다
                if (serverSocket.isClosed()) {
                    break;
                }
                log.log(Level.WARNING, "연결 수락 실패", e);
            }
        }
    }

    /** 실제로 열린 포트 번호. 0으로 시작했을 때 어떤 포트가 열렸는지 알 수 있다. */
    public int port() {
        return serverSocket.getLocalPort();
    }

    /** 서버를 멈춘다. 더 이상 연결을 받지 않고 실행기도 종료한다. */
    public void stop() throws IOException {
        serverSocket.close();   // accept() 대기를 깨워 acceptLoop를 끝낸다
        executor.shutdown();    // 처리 중인 연결은 마치고, 새 작업은 받지 않는다
    }
}
