# 단계 1 설계 — 소켓으로 HTTP 서버 만들기

> 작성일: ✍️ · 상태: 초안

## 1. 목표

`java.net.ServerSocket`만으로 브라우저와 `curl`의 HTTP/1.1 요청을 받아 올바른 응답을 돌려준다. 그 위에서 회원가입, 로그인, 게시판이 동작해야 한다.

## 2. 요구사항

### 기능

- [ ] 요청 라인, 헤더, 바디(`Content-Length` 기준)를 파싱한다
- [ ] 쿼리스트링과 `application/x-www-form-urlencoded` 바디를 해석한다 (URL 디코딩 포함)
- [ ] `src/main/resources/static` 아래 정적 파일을 응답하고, 확장자별 `Content-Type`을 붙인다
- [ ] 상태 코드 200, 302, 400, 401, 404, 405, 500을 상황에 맞게 응답한다
- [ ] 쿠키로 세션 ID를 주고받고, 서버 메모리에 세션을 저장한다
- [ ] 공통 도메인의 모든 기능(회원가입, 로그인, 로그아웃, 게시글)이 동작한다

### 비기능

- 동시에 여러 연결을 처리한다 (연결마다 스레드)
- 잘못된 요청이나 핸들러 예외가 와도 서버 프로세스는 계속 동작한다
- 실행 코드는 JDK 외의 라이브러리를 쓰지 않는다 (테스트 도구는 허용)

### 범위 밖

HTTPS, HTTP/2, `chunked` 전송, `keep-alive`(선택 과제), 멀티파트 업로드

## 3. 패키지와 클래스 구조

```
onboarding
├── Application              진입점. 객체를 만들고 연결한 뒤 서버 실행
├── server
│   ├── HttpServer           포트를 열고 연결을 받아 스레드에 넘김
│   └── ConnectionHandler    연결 하나: 파싱 → 처리 → 응답
├── http
│   ├── HttpRequestParser    바이트 스트림 → HttpRequest
│   ├── HttpRequest          파싱된 요청 (불변)
│   ├── HttpResponse         응답 + HTTP 형식으로 쓰기
│   ├── HttpHeaders / HttpMethod / HttpStatus / Cookie
│   └── MalformedRequestException
├── session
│   ├── Session              속성 저장소 + ID
│   └── SessionManager       ID → Session (ConcurrentHashMap)
├── handler
│   ├── Handler              요청 → 응답 인터페이스
│   ├── RequestDispatcher    (메서드, 경로) → Handler
│   └── StaticResourceHandler
└── app                      도메인 (단계 4까지 그대로 가져갈 부분)
    ├── user   (User, UserRepository, UserService, SignUpHandler, LoginHandler, LogoutHandler)
    └── article(Article, ArticleRepository, ArticleService, ArticleListHandler, ...)
```

```mermaid
classDiagram
    direction LR
    class HttpServer {
        -int port
        -ExecutorService executor
        +start()
    }
    class ConnectionHandler {
        +run()
    }
    class HttpRequestParser {
        +parse(InputStream) HttpRequest
    }
    class RequestDispatcher {
        -Map~RouteKey, Handler~ routes
        +register(method, path, handler)
        +dispatch(request) HttpResponse
    }
    class Handler {
        <<interface>>
        +handle(request) HttpResponse
    }
    class SessionManager {
        +getOrCreate(request) Session
    }
    HttpServer --> ConnectionHandler : 연결마다 생성
    ConnectionHandler --> HttpRequestParser
    ConnectionHandler --> RequestDispatcher
    RequestDispatcher --> Handler
    Handler <|.. StaticResourceHandler
    Handler <|.. SignUpHandler
    Handler <|.. LoginHandler
    LoginHandler --> SessionManager
    SignUpHandler --> UserService
    LoginHandler --> UserService
```

## 4. 요청 처리 흐름

```mermaid
sequenceDiagram
    participant B as 브라우저
    participant S as HttpServer
    participant C as ConnectionHandler
    participant P as HttpRequestParser
    participant D as RequestDispatcher
    participant H as Handler
    B->>S: TCP 연결
    S->>C: 스레드에 연결 전달 (accept 직후)
    B->>C: POST /login (헤더 + 바디)
    C->>P: parse(InputStream)
    P-->>C: HttpRequest
    C->>D: dispatch(request)
    D->>H: handle(request)
    H-->>D: HttpResponse (302, Set-Cookie)
    D-->>C: HttpResponse
    C->>B: 상태 라인 + 헤더 + 바디 쓰기
    C->>C: 소켓 닫기
```

예외 흐름: 파싱 중 `MalformedRequestException` → 400, 핸들러의 그 밖의 `RuntimeException` → 500, 입출력 오류 → 로그만 남기고 연결 종료.

## 5. 핵심 설계 결정

| 결정 | 선택 | 이유 | 검토한 대안 |
| --- | --- | --- | --- |
| 스레드 모델 | 연결마다 가상 스레드 (`newVirtualThreadPerTaskExecutor`) | 블로킹 I/O 코드를 그대로 쓰면서 연결 수가 늘어도 부담이 적음 | 고정 크기 스레드풀(Tomcat 방식), NIO 셀렉터 |
| 줄 읽기 | `InputStream`에서 바이트 단위로 직접 읽기 | `Content-Length`가 바이트 단위라 `BufferedReader`와 섞으면 바디 길이가 어긋남 | `BufferedReader.readLine()` |
| 헤더 이름 | 소문자로 정규화해 저장 | HTTP 헤더 이름은 대소문자를 구분하지 않음 (RFC 9110) | `TreeMap(CASE_INSENSITIVE_ORDER)` |
| 요청 객체 | 불변 `record` | 핸들러가 요청을 바꾸지 못하게 해서 흐름을 단순하게 유지 | 가변 객체 + setter |
| 핸들러 등록 | `Application`에서 직접 `register` | 단계 2에서 애노테이션 스캔으로 바꿀 지점을 한곳으로 모음 | 핸들러마다 정적 등록 |
| 세션 저장소 | `ConcurrentHashMap<String, Session>` | 여러 스레드가 동시에 접근하므로 | `synchronized` + `HashMap` |
| 세션 ID | `UUID.randomUUID()` | 추측하기 어려운 값이어야 함 | 증가하는 숫자 (위험) |
| 경로 탈출 방지 | 경로에 `..` 포함 시 400 | `static` 폴더 밖 파일 노출 방지 | 경로 정규화 후 비교 |

✍️ 구현하면서 바꾼 결정이 있으면 표를 고치고 아래 "변경 이력"에 남긴다.

## 6. 다음 단계를 위한 준비

- 요청 파싱(`http`)과 요청 처리(`handler`, `app`)를 분리해 둔다. 단계 2는 처리 쪽만 바꾼다.
- `Handler` 인터페이스는 단계 2에서 "애노테이션 붙은 메서드"로 대체된다. 핸들러 안에 HTTP 파싱 코드를 넣지 않는다.
- 핸들러 객체를 `new`로 만드는 코드는 `Application` 한곳에만 둔다. 단계 3에서 DI 컨테이너로 바뀐다.
- `app` 패키지의 도메인(`User`, `UserService` 등)은 HTTP 클래스에 의존하지 않게 만든다. 단계 4까지 거의 그대로 가져간다.

## 7. 테스트 계획

| 대상 | 방법 | 확인할 것 |
| --- | --- | --- |
| `HttpRequestParser` | 문자열 → `ByteArrayInputStream` | 요청 라인, 쿼리, 헤더 대소문자, 바디 길이, 한글 디코딩, 잘못된 형식 |
| `HttpResponse` | `ByteArrayOutputStream`에 쓰고 문자열 비교 | 상태 라인, `Content-Length`, 빈 줄 위치 |
| `RequestDispatcher` | 가짜 `Handler` 등록 | 매칭, fallback, 405 |
| `SessionManager` | 단위 테스트 | 생성, 조회, 만료 |
| 전체 | 테스트에서 서버를 임의 포트로 띄우고 `HttpClient`로 요청 | 회원가입 → 로그인 → 글쓰기 시나리오 |

## 8. 일정

| 기간 | 할 일 |
| --- | --- |
| 1~2일차 | 이 문서 확정, `curl -v`로 실제 요청 관찰 |
| 3~5일차 | 서버 루프, 파서, 응답, 정적 파일 |
| 6~8일차 | 폼 파싱, 쿠키와 세션, 회원가입과 로그인, 게시판 |
| 9~11일차 | 테스트, 예외 처리 정리, 리팩터링 |
| 12~14일차 | README 완성, `step1` 태그 |

## 9. 열린 질문

- [ ] 외부 라이브러리 허용 범위 (테스트 도구 외에 JSON 라이브러리 등)
- [ ] 화면(HTML)을 어느 수준까지 만들어야 하는지
- [ ] `keep-alive` 지원이 필수인지

## 변경 이력

| 날짜 | 내용 |
| --- | --- |
| ✍️ | 초안 작성 |
