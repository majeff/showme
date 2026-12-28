/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.service.impl.SidebarServiceImplTest
   Module Description   : Sidebar 快取與檔案服務單元測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.Collections;
import java.util.Date;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionOperations;

import cc.macloud.core.account.entity.Sidebar;
import cc.macloud.core.account.entity.User;
import cc.macloud.core.account.service.PermissionService;
import cc.macloud.core.account.service.SidebarService;
import cc.macloud.core.common.dao.ObjectDao;
import cc.macloud.core.common.service.TemplateService;

/** 驗證 Sidebar 快取、遞迴時間與使用者 HTML 檔案策略。 */
public class SidebarServiceImplTest {
	@Rule
	public TemporaryFolder temporaryFolder = new TemporaryFolder();

	private SidebarServiceImpl service;
	private ObjectDao<Sidebar> dao;
	private TemplateService templateService;

	@Before
	@SuppressWarnings("unchecked")
	public void setUp() throws Exception {
		service = SidebarServiceImpl.getInstance();
		dao = mock(ObjectDao.class);
		templateService = mock(TemplateService.class);
		service.setDao(dao);
		setField(service, "templateService", templateService);
		setField(service, "checkDate", "never");
		setField(service, "activeSidebars", new java.util.ArrayList<Sidebar>());
		setField(service, "lastModify", new Date(100));
		service.setStaticHtmlFolder(temporaryFolder.getRoot().getAbsolutePath());
		TransactionOperations transactions = mock(TransactionOperations.class);
		org.mockito.Mockito.doAnswer(invocation -> {
			java.util.function.Consumer<org.springframework.transaction.TransactionStatus> action = invocation.getArgument(0);
			action.accept(null);
			return null;
		}).when(transactions).executeWithoutResult(any());
		service.setTransactionOperations(transactions);
	}

	@Test
	public void createsDefaultSidebarsDuringInitialization() throws Exception {
		when(dao.get(SidebarService.SYSTEM_ROOT)).thenReturn(null);
		when(dao.get(SidebarService.LOGOUT)).thenReturn(null);
		when(dao.getListPageable(any(), any(), eq(0), eq(-1))).thenReturn(Collections.emptyList());
		when(dao.saveOrUpdate(any())).thenAnswer(invocation -> invocation.getArgument(0));

		service.afterPropertiesSet();

		verify(dao, times(2)).saveOrUpdate(any());
		org.mockito.ArgumentCaptor<Sidebar> saved = org.mockito.ArgumentCaptor.forClass(Sidebar.class);
		verify(dao, times(2)).saveOrUpdate(saved.capture());
		Sidebar root = saved.getAllValues().get(0);
		assertEquals(java.util.List.of(SidebarService.COMPANY_ANNOUNCEMENT, SidebarService.ACCOUNT_MANAGEMENT),
				root.getChildCode());
		assertTrue(root.getPermissions().contains(PermissionService.LOGIN_NAME));
	}

	@Test
	public void keepsExistingDefaultSidebarsDuringInitialization() throws Exception {
		when(dao.get(SidebarService.SYSTEM_ROOT)).thenReturn(new Sidebar(SidebarService.SYSTEM_ROOT, "existing", "/"));
		when(dao.get(SidebarService.LOGOUT)).thenReturn(new Sidebar(SidebarService.LOGOUT, "existing", "/logout"));
		when(dao.getListPageable(any(), any(), eq(0), eq(-1))).thenReturn(Collections.emptyList());

		service.afterPropertiesSet();

		verify(dao, never()).saveOrUpdate(any());
	}

	@Test
	public void cachesTopSidebarsUntilNextReloadWindow() throws Exception {
		Sidebar sidebar = new Sidebar("HOME", "Home", "/home");
		when(dao.getListPageable(any(), any(), eq(0), eq(-1))).thenReturn(Collections.singletonList(sidebar));

		assertSame(sidebar, service.getTop().get(0));
		assertSame(sidebar, service.getTop().get(0));
		verify(dao, times(1)).getListPageable(any(), any(), eq(0), eq(-1));
	}

	@Test
	public void calculatesLatestModifyTimeRecursivelyAndOnSave() throws Exception {
		Sidebar parent = sidebarAt("PARENT", new Date(1_000));
		Sidebar child = sidebarAt("CHILD", new Date(2_000));
		parent.addChild(child);
		when(dao.getListPageable(any(), any(), eq(0), eq(-1))).thenReturn(Collections.singletonList(parent));

		service.checkLastModify();
		assertEquals(new Date(2_000), service.getLastModify());

		Sidebar saved = sidebarAt("SAVED", new Date(3_000));
		when(dao.saveOrUpdate(saved)).thenReturn(saved);
		assertSame(saved, service.save(saved));
		assertEquals(new Date(3_000), service.getLastModify());
	}

	@Test
	public void buildsAndWritesSidebarForUser() throws Exception {
		User user = new User("jeff");
		Sidebar sidebar = new Sidebar("HOME", "Home", "/home");
		when(dao.getListPageable(any(), any(), eq(0), eq(-1))).thenReturn(Collections.singletonList(sidebar));
		when(templateService.format(eq("account/User.sidebar"), any())).thenReturn("<nav>home</nav>");

		assertEquals("<nav>home</nav>", service.buildSidebar(user));
		File file = new File(temporaryFolder.getRoot(), "user" + File.separator + "jeff.html");
		assertEquals("<nav>home</nav>", Files.readString(file.toPath()));
		verify(templateService).format(eq("account/User.sidebar"), any());
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		try {
			SecurityContextHolder.clearContext();
			assertNull(service.buildSidebar(null));
		} finally {
			SecurityContextHolder.getContext().setAuthentication(authentication);
		}
	}

	@Test
	public void rebuildsMissingOrStaleSidebarAndReusesCurrentFile() throws Exception {
		User user = new User("jeff");
		setModifyDate(user, new Date(1_000));
		Sidebar current = sidebarAt("HOME", new Date(500));
		when(dao.getListPageable(any(), any(), eq(0), eq(-1))).thenReturn(Collections.singletonList(current));
		when(templateService.format(eq("account/User.sidebar"), any())).thenReturn("fresh");

		assertEquals("fresh", service.getSidebar(user));
		File file = new File(temporaryFolder.getRoot(), "user" + File.separator + "jeff.html");
		file.setLastModified(System.currentTimeMillis() + 10_000);
		assertNull(service.getSidebar(user));
		verify(templateService, times(1)).format(eq("account/User.sidebar"), any());
	}

	private Sidebar sidebarAt(String code, Date modifyDate) {
		Sidebar sidebar = new Sidebar(code, code, "/" + code);
		setModifyDate(sidebar, modifyDate);
		return sidebar;
	}

	private void setModifyDate(Object entity, Date modifyDate) {
		try {
			Field field = entity.getClass().getSuperclass().getDeclaredField("modifyDate");
			field.setAccessible(true);
			field.set(entity, modifyDate);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}

	private void setField(Object target, String name, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}
}
