/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.core.web.HomeActionTest
   Module Description   : 測試服務、資料存取與 Web 行為
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.core.web;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.Collections;

import org.junit.Before;
import org.junit.Test;
import org.springframework.ui.ExtendedModelMap;

import cc.macloud.cms.content.entity.Content;
import cc.macloud.cms.content.entity.ContentElement;
import cc.macloud.cms.content.entity.ContentTemplate;
import cc.macloud.cms.content.service.ContentService;

/** 驗證首頁 controller 的 view 與公告清理。 */
public class HomeActionTest {
	private HomeAction action;
	private ContentService contentService;

	@Before
	public void setUp() throws Exception {
		action = new HomeAction();
		contentService = mock(ContentService.class);
		setField(action, "contentService", contentService);
	}

	@Test
	public void returnsLoginView() {
		assertEquals("login", action.login());
	}

	@Test
	public void sanitizesAnnouncementBodies() {
		ContentTemplate template = new ContentTemplate("COMP_ANNOUNCE", "announcement", false, "workflow");
		Content content = new Content(template);
		ContentElement body = new ContentElement();
		body.setClob("<p>ok</p><script>alert(1)</script>");
		content.getElements().put("body", body);
		when(contentService.getPublish("COMP_ANNOUNCE", 0, 15, null)).thenReturn(Collections.singletonList(content));
		ExtendedModelMap model = new ExtendedModelMap();

		assertEquals("index", action.index(model));
		assertEquals(Collections.singletonList(content), model.get("contents"));
		assertTrue(model.get("safeBodies").toString().contains("ok"));
		assertTrue(!model.get("safeBodies").toString().contains("script"));
	}

	private void setField(Object target, String name, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}
}
