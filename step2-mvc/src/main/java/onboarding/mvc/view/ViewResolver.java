package onboarding.mvc.view;

/**
 * 뷰 이름을 View 객체로 바꾼다.
 *   "redirect:/login" → RedirectView("/login")
 *   "articles/new"    → TemplateView("templates/articles/new.html")
 * (Spring의 InternalResourceViewResolver, ThymeleafViewResolver에 해당)
 */
public class ViewResolver {

    private static final String REDIRECT_PREFIX = "redirect:";

    private final String templateDirectory;  // 템플릿 파일이 있는 클래스패스 폴더

    public ViewResolver(String templateDirectory) {
        this.templateDirectory = templateDirectory;
    }

    public View resolve(String viewName) {
        if (viewName.startsWith(REDIRECT_PREFIX)) {
            return new RedirectView(viewName.substring(REDIRECT_PREFIX.length()));
        }
        return new TemplateView(templateDirectory + "/" + viewName + ".html");
    }
}
