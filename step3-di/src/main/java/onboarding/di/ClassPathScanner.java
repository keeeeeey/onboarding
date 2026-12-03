package onboarding.di;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.stream.Stream;

/**
 * 패키지 안의 모든 클래스를 찾는다.
 *
 * 원리: 패키지 이름 "onboarding.app"을 경로 "onboarding/app"으로 바꾼 뒤,
 * 클래스로더에게 그 경로의 폴더 위치를 물어보고, 그 아래 .class 파일을 모두 찾아
 * 파일 경로를 다시 클래스 이름으로 바꿔 Class.forName으로 불러온다.
 *
 * 단계 2의 mvc.ClassScanner를 DI 컨테이너로 옮겼다. 이제 컨트롤러뿐 아니라 모든 빈 후보를 찾는 데 쓴다.
 *
 * 한계: 빌드 폴더(file:)만 지원하고 jar 안의 클래스는 찾지 못한다.
 * (Spring은 jar도 읽을 수 있는 ClassPathScanningCandidateComponentProvider를 쓴다)
 */
public final class ClassPathScanner {

    private ClassPathScanner() {
    }

    public static List<Class<?>> scan(String basePackage) {
        String packagePath = basePackage.replace('.', '/');  // onboarding.app → onboarding/app
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        List<Class<?>> classes = new ArrayList<>();
        try {
            // 같은 패키지가 여러 위치(예: main, test 빌드 폴더)에 있을 수 있어 목록으로 돌려준다
            Enumeration<URL> roots = classLoader.getResources(packagePath);
            while (roots.hasMoreElements()) {
                URL root = roots.nextElement();
                if (!"file".equals(root.getProtocol())) {
                    continue;  // jar 등은 지원하지 않음
                }
                Path rootPath = Path.of(root.toURI());
                classes.addAll(scanDirectory(rootPath, basePackage, classLoader));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
        return classes;
    }

    private static List<Class<?>> scanDirectory(Path rootPath, String basePackage, ClassLoader classLoader)
            throws IOException {
        // Files.walk: 하위 폴더까지 모든 파일을 순회한다. 다 쓰면 닫아야 하므로 try-with-resources
        try (Stream<Path> files = Files.walk(rootPath)) {
            return files
                    .filter(path -> path.toString().endsWith(".class"))
                    .map(path -> toClassName(rootPath, path, basePackage))  // 파일 경로 → 클래스 이름
                    .<Class<?>>map(name -> load(name, classLoader))  // 타입을 명시해야 List<Class<?>>로 모을 수 있다
                    .toList();
        }
    }

    // .../onboarding/app/user/UserController.class → onboarding.app.user.UserController
    private static String toClassName(Path rootPath, Path classFile, String basePackage) {
        String relative = rootPath.relativize(classFile).toString();     // user/UserController.class
        String withoutExtension = relative.substring(0, relative.length() - ".class".length());
        return basePackage + "." + withoutExtension.replace(java.io.File.separatorChar, '.');
    }

    private static Class<?> load(String className, ClassLoader classLoader) {
        try {
            // initialize=false: 클래스를 불러오기만 하고 static 블록은 실행하지 않는다
            return Class.forName(className, false, classLoader);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("클래스를 불러올 수 없습니다: " + className, e);
        }
    }
}
