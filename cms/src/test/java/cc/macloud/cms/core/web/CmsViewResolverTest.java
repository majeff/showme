/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.core.web.CmsViewResolverTest
   Module Description   : CMS 檢視解析器測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.core.web;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.Locale;

import org.junit.Test;
import org.springframework.web.servlet.View;

public class CmsViewResolverTest {

	@Test
	public void resolvesKnownLogicalViews() throws Exception {
		View view = new CmsViewResolver().resolveViewName("account.user.list", Locale.ROOT);

		assertNotNull(view);
	}

	@Test
	public void rejectsUnknownAndPathLikeViewNames() throws Exception {
		CmsViewResolver resolver = new CmsViewResolver();

		assertNull(resolver.resolveViewName("unknown", Locale.ROOT));
		assertNull(resolver.resolveViewName("../account/userList.jsp", Locale.ROOT));
		assertNull(resolver.resolveViewName("/WEB-INF/jsp/account/userList.jsp", Locale.ROOT));
	}
}
