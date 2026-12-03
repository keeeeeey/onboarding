// 루트 프로젝트 이름
rootProject.name = "onboarding-was"

// 단계별 모듈. 각 폴더가 독립된 Gradle 프로젝트로 빌드된다
include("step1-http-server")   // 단계 1: 소켓으로 HTTP 서버 만들기
include("step2-mvc")           // 단계 2: MVC 프레임워크 만들기
include("step3-di")            // 단계 3: DI 컨테이너 만들기
include("step4-spring-boot")   // 단계 4: Spring Boot로 재작성
