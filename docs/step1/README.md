# 단계 1 — 소켓으로 HTTP 서버 만들기

`ServerSocket`만으로 만든 HTTP/1.1 서버입니다. 외부 라이브러리 없이 회원가입, 로그인, 게시판이 동작합니다.

## 실행

```bash
./gradlew run            # http://localhost:8080
./gradlew test
curl -v http://localhost:8080/
```

## 요청 하나가 처리되는 과정

```mermaid
flowchart LR
    A[ServerSocket.accept] --> B[가상 스레드에 전달]
    B --> C[HttpRequestParser<br/>바이트 → HttpRequest]
    C --> D[RequestDispatcher<br/>메서드+경로로 Handler 찾기]
    D --> E[Handler 실행]
    E --> F[HttpResponse.writeTo<br/>상태 라인·헤더·바디]
    F --> G[소켓 닫기]
    C -- 형식 오류 --> X[400]
    E -- 예외 --> Y[500]
```

1. `HttpServer`가 `accept()`로 연결을 받으면 곧바로 가상 스레드에 넘기고 다음 연결을 기다립니다.
2. `ConnectionHandler`가 `HttpRequestParser`로 요청 라인, 헤더, 바디를 읽어 `HttpRequest`를 만듭니다.
3. `RequestDispatcher`가 (메서드, 경로)로 등록된 `Handler`를 찾습니다. 없으면 정적 파일로 처리합니다.
4. 핸들러가 돌려준 `HttpResponse`를 HTTP 형식의 바이트로 써서 보냅니다.

## 왜 이렇게 설계했는가

**바이트 단위로 직접 줄을 읽는다.** `Content-Length`는 글자 수가 아니라 바이트 수입니다. `BufferedReader`는 내부에 미리 읽어둔 버퍼가 있어서, 헤더를 `BufferedReader`로 읽고 바디를 `InputStream`으로 읽으면 바디 앞부분이 사라집니다. 한글 바디에서는 글자 수와 바이트 수도 다릅니다.

**스레드 모델로 가상 스레드를 골랐다.** 연결마다 블로킹 I/O 코드를 단순하게 쓸 수 있고, 연결 수가 늘어도 OS 스레드를 하나씩 쓰지 않습니다. ✍️ 고정 스레드풀과 비교해 본 결과(부하 테스트 수치 등)를 적기

**요청 파싱과 요청 처리를 나눴다.** `http` 패키지는 HTTP 형식만 알고, `handler`와 `app`은 `HttpRequest` 객체만 봅니다. 단계 2에서는 처리 쪽만 MVC로 바꾸면 됩니다.

**예외를 상태 코드로 바꾸는 곳을 한곳에 모았다.** `ConnectionHandler`에서 형식 오류는 400, 그 밖의 예외는 500으로 바꿉니다. 핸들러 하나가 실패해도 서버는 계속 동작합니다.

**세션은 쿠키 + 서버 메모리로 구현했다.** 로그인에 성공하면 추측하기 어려운 UUID를 세션 ID로 만들어 `Set-Cookie`로 내려보내고, 서버는 `ConcurrentHashMap`에 세션을 보관합니다. ✍️ `HttpOnly`, 만료 시간 처리 방식 적기

## Spring에서는 이걸 어떻게 하는가

| 직접 만든 것 | Spring / Tomcat에서 해당하는 것 |
| --- | --- |
| `HttpServer` (ServerSocket + 가상 스레드) | Tomcat `Connector`, `Http11NioProtocol`, 스레드풀(`server.tomcat.threads.max`, 기본 200). Spring Boot 3.2+는 `spring.threads.virtual.enabled=true`로 가상 스레드 사용 가능 |
| `HttpRequestParser` | Tomcat `Http11InputBuffer` |
| `HttpRequest` / `HttpResponse` | `HttpServletRequest` / `HttpServletResponse` |
| `RequestDispatcher` | 서블릿 컨테이너의 URL → 서블릿 매핑 (단계 2에서 `DispatcherServlet`) |
| `StaticResourceHandler` | `ResourceHttpRequestHandler` (`classpath:/static/`) |
| `SessionManager` | Tomcat `StandardManager`, `HttpSession`, `JSESSIONID` 쿠키 |
| 400/500 변환 | Tomcat 오류 처리, Spring Boot `BasicErrorController` |

가장 큰 차이: Tomcat은 NIO 셀렉터로 "연결 대기"와 "요청 처리"를 분리해서, 요청이 없는 연결이 스레드를 붙잡지 않습니다. 이 서버는 연결 하나가 스레드 하나를 끝까지 차지합니다.

## 테스트

| 대상 | 확인한 것 |
| --- | --- |
| `HttpRequestParser` | 요청 라인, 쿼리스트링, 한글 디코딩, 헤더 대소문자, 바디 길이, 잘못된 형식 |
| `HttpResponse` | 상태 라인과 헤더 형식 |
| `RequestDispatcher` | 경로 매칭, fallback, 405 |
| 시나리오 | 회원가입 → 로그인 → 글쓰기 → 로그아웃 |

✍️ 커버리지나 테스트 개수

## 회고

- 직접 만들면서 이해하게 된 것: ✍️
- 어려웠던 것과 해결 방법: ✍️
- 아직 모르는 것, 다음에 알아볼 것: ✍️
- 단계 2로 넘어가며 바꾸고 싶은 구조: ✍️
