/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.web.AbstractActionTest
   Module Description   : 測試服務、資料存取與 Web 行為
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.web;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

import java.util.Date;

import org.junit.Test;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.servlet.ModelAndView;

import cc.macloud.core.common.utils.editor.DateEditor;
import jakarta.servlet.http.HttpServletRequest;

/** 驗證 controller 共用錯誤處理與日期 binder。 */
public class AbstractActionTest {
	private final AbstractAction action = new AbstractAction() { };

	@Test
	public void registersDateEditor() {
		WebDataBinder binder = new WebDataBinder(new Object());
		action.prepare(mock(HttpServletRequest.class), binder);
		assertNotNull(binder.findCustomEditor(Date.class, null));
		assertEquals(DateEditor.class, binder.findCustomEditor(Date.class, null).getClass());
	}

	@Test
	public void convertsExceptionToErrorView() {
		ModelAndView view = action.handleAllExceptions(new IllegalStateException("broken"));
		assertEquals("errors", view.getViewName());
		assertEquals("broken", view.getModel().get("error"));
	}
}
