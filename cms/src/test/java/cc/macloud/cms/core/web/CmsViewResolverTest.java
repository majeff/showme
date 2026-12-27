/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.core.web.CmsViewResolverTest
   Module Description   : CMS 檢視解析器測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.core.web;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.Locale;

import org.junit.Test;
import org.springframework.web.servlet.View;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CmsViewResolverTest {

	@Test
	public void resolvesKnownLogicalViews() throws Exception {
		View view = new CmsViewResolver().resolveViewName("account.user.list", Locale.ROOT);

		assertNotNull(view);
	}

	@Test
	public void marksUserEditViewForValidation() throws Exception {
		View view = new CmsViewResolver().resolveViewName("account.user.edit", Locale.ROOT);
		HttpServletRequest request = mock(HttpServletRequest.class);
		HttpServletResponse response = mock(HttpServletResponse.class);
		RequestDispatcher dispatcher = mock(RequestDispatcher.class);
		when(request.getRequestDispatcher("/WEB-INF/jsp/layout/main.jsp")).thenReturn(dispatcher);

		view.render(Collections.singletonMap("user", new Object()), request, response);

		verify(request).setAttribute("right", "/WEB-INF/jsp/account/userEdit.jsp");
		verify(request).setAttribute("validatorName", "user");
		verify(dispatcher).forward(request, response);
	}

	@Test
	public void rejectsUnknownAndPathLikeViewNames() throws Exception {
		CmsViewResolver resolver = new CmsViewResolver();

		assertNull(resolver.resolveViewName("unknown", Locale.ROOT));
		assertNull(resolver.resolveViewName("../account/userList.jsp", Locale.ROOT));
		assertNull(resolver.resolveViewName("/WEB-INF/jsp/account/userList.jsp", Locale.ROOT));
	}
}
