// 단계 2 빌드 설정
plugins {
    java          // 자바 컴파일, 테스트, jar
    application   // ./gradlew :step2-mvc:run 으로 실행
}

java {
    // Java 21로 컴파일하고 실행한다 (가상 스레드, record, 패턴 매칭 사용)
    toolchain { languageVersion = JavaLanguageVersion.of(21) }
}

repositories { mavenCentral() }  // 라이브러리를 받을 저장소

dependencies {
    // 실행 코드는 JDK만 쓴다. 아래는 테스트에서만 쓰는 라이브러리
    testImplementation(platform("org.junit:junit-bom:5.11.4"))     // JUnit 버전 묶음
    testImplementation("org.junit.jupiter:junit-jupiter")          // @Test 등
    testImplementation("org.assertj:assertj-core:3.27.3")          // assertThat 검증 문법
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")  // 테스트 실행기
}

application { mainClass = "onboarding.Application" }  // run 할 때 실행할 클래스

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"               // 한글 주석·문자열이 깨지지 않게
    options.compilerArgs.add("-parameters")  // 파라미터 이름을 클래스 파일에 남김 (리플렉션으로 @RequestParam 이름 생략 가능)
}

tasks.test { useJUnitPlatform() }  // JUnit 5로 테스트 실행
