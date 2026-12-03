// 단계 4 빌드 설정: Spring Boot
plugins {
    java
    // Spring Boot 플러그인: bootRun(실행), bootJar(실행 가능한 jar) 작업을 추가한다
    id("org.springframework.boot") version "4.2.0"
}

java {
    toolchain { languageVersion = JavaLanguageVersion.of(21) }
}

repositories { mavenCentral() }

dependencies {
    // Spring Boot가 검증해 둔 라이브러리 버전 묶음(BOM). 아래 의존성에 버전을 적지 않아도 된다
    implementation(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))

    // Spring MVC + 내장 Tomcat + Jackson(JSON). 단계 1~3에서 직접 만든 서버·MVC·JSON을 대신한다
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    // Thymeleaf 템플릿 엔진. 단계 2의 TemplateView를 대신한다
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")

    // 테스트: JUnit 5, AssertJ, Spring 테스트 지원
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    // Spring도 @PathVariable 등의 이름을 생략하려면 이 옵션이 필요하다 (Spring Boot 플러그인이 자동으로 켜 준다)
    options.compilerArgs.add("-parameters")
}

tasks.test { useJUnitPlatform() }
