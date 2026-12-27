/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.core.web.CmsViewResolver
   Module Description   : 以白名單將邏輯檢視名稱對應至 JSP
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.core.web;

import java.util.Locale;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.web.servlet.View;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.view.InternalResourceView;

public class CmsViewResolver implements ViewResolver {

	private static final String MAIN_LAYOUT = "/WEB-INF/jsp/layout/main.jsp";
	private static final Map<String, String> PAGE_PATHS = Map.of(
			"index", "/WEB-INF/jsp/content/contentListOnly.jsp",
			"account.user.list", "/WEB-INF/jsp/account/userList.jsp",
			"account.user.view", "/WEB-INF/jsp/account/userView.jsp",
			"account.user.edit", "/WEB-INF/jsp/account/userEdit.jsp",
			"content.content.list", "/WEB-INF/jsp/content/contentList.jsp",
			"content.content.listonly", "/WEB-INF/jsp/content/contentListOnly.jsp",
			"content.content.view", "/WEB-INF/jsp/content/contentView.jsp",
			"content.content.edit", "/WEB-INF/jsp/content/contentEdit.jsp");

	@Override
	public View resolveViewName(String viewName, Locale locale) {
		if ("login".equals(viewName) || "errors".equals(viewName)) {
			return new InternalResourceView("/WEB-INF/jsp/layout/login.jsp");
		}
		String pagePath = PAGE_PATHS.get(viewName);
		return pagePath == null ? null : new MainLayoutView(pagePath, "account.user.edit".equals(viewName));
	}

	private static class MainLayoutView implements View {

		private final String pagePath;
		private final boolean userEdit;

		MainLayoutView(String pagePath, boolean isUserEdit) {
			this.pagePath = pagePath;
			this.userEdit = isUserEdit;
		}

		@Override
		public String getContentType() {
			return "text/html;charset=UTF-8";
		}

		@Override
		public void render(Map<String, ?> model, HttpServletRequest request, HttpServletResponse response)
				throws Exception {
			if (model != null) {
				model.forEach(request::setAttribute);
			}
			request.setAttribute("right", pagePath);
			if (userEdit) {
				request.setAttribute("validatorName", "user");
			}
			response.setContentType(getContentType());
			request.getRequestDispatcher(MAIN_LAYOUT).forward(request, response);
		}
	}
}
