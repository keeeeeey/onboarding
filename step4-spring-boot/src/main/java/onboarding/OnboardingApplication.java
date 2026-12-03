package onboarding;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 프로그램의 시작점.
 *
 * @SpringBootApplication 하나가 단계 1~3의 Application.main에서 직접 하던 일을 모두 대신한다:
 *  - @ComponentScan          : 이 패키지(onboarding) 아래의 @Component 계열을 스캔 (단계 3의 ApplicationContext)
 *  - @EnableAutoConfiguration: 클래스패스를 보고 Tomcat, DispatcherServlet, Jackson, Thymeleaf 등을
 *                              자동으로 빈으로 만들고 연결 (단계 2·3에서 손으로 조립했던 부분)
 *  - @Configuration          : 이 클래스도 설정 클래스로 쓸 수 있음
 */
@SpringBootApplication
public class OnboardingApplication {

    public static void main(String[] args) {
        // 컨테이너를 만들고, 빈을 만들고, 내장 Tomcat을 띄운다
        SpringApplication.run(OnboardingApplication.class, args);
    }
}
