/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.web.UserActionTest
   Module Description   : 測試服務、資料存取與 Web 行為
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.web;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.Collections;

import org.junit.Before;
import org.junit.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import cc.macloud.core.account.entity.Group;
import cc.macloud.core.account.entity.User;
import cc.macloud.core.account.service.GroupService;
import cc.macloud.core.account.service.UserService;
import cc.macloud.core.common.entity.SimplePager;

/** 驗證使用者 controller 的查詢、驗證與 service delegation。 */
public class UserActionTest {
	private UserAction action;
	private UserService userService;
	private GroupService groupService;
	private Validator validator;

	@Before
	public void setUp() throws Exception {
		action = new UserAction();
		userService = mock(UserService.class);
		groupService = mock(GroupService.class);
		validator = mock(Validator.class);
		setField(action, "userService", userService);
		setField(action, "groupService", groupService);
		setField(action, "beanValidator", validator);
	}

	@Test
	public void returnsEmptyListView() {
		ExtendedModelMap model = new ExtendedModelMap();
		assertEquals("account.user.list", action.list(new User(), new SimplePager(), errors(new User(), "qryForm"), model));
		assertEquals(Collections.emptyList(), model.get("users"));
		assertEquals(null, model.get("objs"));
	}

	@Test
	public void searchesUsersAndPopulatesPager() throws Exception {
		SimplePager pager = new SimplePager();
		User query = new User();
		query.setLoginId("jeff");
		when(userService.getListSize(any())).thenReturn(1L);
		when(userService.getList(any(Integer.class), any(Integer.class), any(), any())).thenReturn(Collections.singletonList(new User("jeff")));
		ExtendedModelMap model = new ExtendedModelMap();

		assertEquals("account.user.list", action.search(query, pager, null, errors(query, "qryForm"), model));
		assertEquals(1L, pager.getTotalSize());
		assertEquals(1, ((java.util.List<?>) model.get("objs")).size());
	}

	@Test
	public void rejectsMissingUserAndRejectsInvalidSave() throws Exception {
		ExtendedModelMap model = new ExtendedModelMap();
		Errors viewErrors = errors(new User(), "user");
		assertEquals("account.user.list", action.view("missing", new User(), viewErrors, model));
		assertEquals(1, viewErrors.getErrorCount());

		User form = new User("new-user");
		Errors saveErrors = errors(form, "user");
		doAnswer(invocation -> {
			((Errors) invocation.getArgument(1)).reject("invalid");
			return null;
		}).when(validator).validate(any(), any());
		when(groupService.getList(0, -1, null, null)).thenReturn(Collections.singletonList(new Group("G", "group")));

		assertEquals("account.user.edit", action.save("new-user", form, saveErrors, model));
		verify(groupService).getList(0, -1, null, null);
	}

	@Test
	public void loadsViewAndEditModels() throws Exception {
		User user = new User("jeff");
		when(userService.get("jeff")).thenReturn(user);
		ExtendedModelMap model = new ExtendedModelMap();

		assertEquals("account.user.view", action.view("jeff", new User(), errors(new User(), "user"), model));
		assertSame(user, model.get("user"));
		when(groupService.getList(0, -1, null, null)).thenReturn(Collections.emptyList());
		assertEquals("account.user.edit", action.edit("jeff", new User(), errors(new User(), "user"), model));
	}

	private Errors errors(Object target, String name) {
		return new BeanPropertyBindingResult(target, name);
	}

	private void setField(Object target, String name, Object value) throws Exception {
		Class<?> type = target.getClass();
		Field declared = null;
		while (type != null && declared == null) {
			try {
				declared = type.getDeclaredField(name);
			} catch (NoSuchFieldException ignored) {
				type = type.getSuperclass();
			}
		}
		declared.setAccessible(true);
		declared.set(target, value);
	}
}
