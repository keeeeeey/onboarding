# 온보딩 과제 문서

하나의 애플리케이션(회원가입, 로그인, 게시판)을 4단계에 걸쳐 키운다. 단계 1~3에서는 Spring이 내부에서 해주는 일을 직접 만들고, 단계 4에서 같은 기능을 Spring Boot로 다시 만들어 비교한다.

| 단계 | 주제 | 설계 | 정리 |
| --- | --- | --- | --- |
| 1 | 소켓으로 HTTP 서버 만들기 | [design.md](step1/design.md) | [README.md](step1/README.md) |
| 2 | MVC 프레임워크 만들기 | [design.md](step2/design.md) | [README.md](step2/README.md) |
| 3 | DI 컨테이너 만들기 | [design.md](step3/design.md) | [README.md](step3/README.md) |
| 4 | Spring Boot로 재작성 | [design.md](step4/design.md) | [README.md](step4/README.md) |

## 문서 사용법

- `design.md`는 **1~2일차**에 확정한다. 구현하다 바뀐 내용은 "변경 이력"에 남긴다.
- `README.md`는 **12~14일차**에 완성한다. `✍️` 표시가 있는 곳은 직접 겪은 내용으로 채워야 하는 부분이다.
- 각 단계가 끝나면 Git 태그(`step1`~`step4`)를 남긴다.

## 공통 도메인

| 기능 | 메서드 | 경로 | 로그인 필요 |
| --- | --- | --- | --- |
| 메인 페이지 | GET | `/` | |
| 회원가입 폼 | GET | `/users/signup` | |
| 회원가입 | POST | `/users` | |
| 로그인 폼 | GET | `/login` | |
| 로그인 | POST | `/login` | |
| 로그아웃 | POST | `/logout` | ✅ |
| 게시글 목록 | GET | `/articles` | |
| 게시글 작성 | POST | `/articles` | ✅ |
| 게시글 조회 | GET | `/articles/{id}` (단계 1은 `/articles?id=1`) | |

데이터는 모든 단계에서 메모리(`Map`)에 저장한다. DB는 과제 범위 밖으로 둔다. ✍️ 범위가 다르면 담당자 확인 후 수정
