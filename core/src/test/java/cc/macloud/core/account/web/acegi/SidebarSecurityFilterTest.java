/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.web.acegi.SidebarSecurityFilterTest
   Module Description   : Sidebar 安全過濾器單元測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.web.acegi;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import cc.macloud.core.account.entity.Permission;
import cc.macloud.core.account.entity.Sidebar;
import cc.macloud.core.account.entity.User;
import cc.macloud.core.account.entity.UserPermission;
import cc.macloud.core.account.service.SidebarService;

/** 驗證 Sidebar URL 權限映射、快取更新、放行與拒絕流程。 */
public class SidebarSecurityFilterTest {
	private SidebarSecurityFilter filter;
	private SidebarService sidebarService;
	private HttpServletRequest request;
	private HttpServletResponse response;
	private FilterChain chain;

	@Before
	public void setUp() throws Exception {
		filter = new SidebarSecurityFilter();
		sidebarService = mock(SidebarService.class);
		request = mock(HttpServletRequest.class);
		response = mock(HttpServletResponse.class);
		chain = mock(FilterChain.class);
		setField(filter, "sidebarService", sidebarService);
	}

	@After
	public void clearContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	public void passesThroughWithoutAuthenticatedUser() throws Exception {
		filter.doFilter(request, response, chain);

		verify(chain).doFilter(request, response);
		verify(sidebarService, never()).getTop();
		verify(request, never()).setAttribute(any(), any());
	}

	@Test
	public void stripsContextPathAndAllowsMatchingPermission() throws Exception {
		Sidebar root = sidebar("ROOT", "/public/");
		root.getPermissions().add("SYSTEM_READ");
		User reader = userWithPermission("SYSTEM_READ");
		authenticate(reader);
		when(request.getRequestURI()).thenReturn("/cms/public/list.do");
		when(request.getContextPath()).thenReturn("/cms");
		when(sidebarService.getTop()).thenReturn(List.of(root));
		when(sidebarService.getLastModify()).thenReturn(new Date(1_000));

		filter.doFilter(request, response, chain);

		verify(request).setAttribute("sideBars", List.of(root));
		verify(chain).doFilter(request, response);
		verify(response, never()).sendError(any(Integer.class), any(String.class));
	}

	@Test
	public void rejectsMatchingUrlWithoutPermission() throws Exception {
		Sidebar root = sidebar("ROOT", null);
		Sidebar child = sidebar("ACCOUNT", "/account/");
		child.getPermissions().add("SYSTEM_ADM");
		root.addChild(child);
		User reader = userWithPermission("SYSTEM_READ");
		authenticate(reader);
		when(request.getRequestURI()).thenReturn("/account/user/list.do");
		when(request.getContextPath()).thenReturn("");
		when(sidebarService.getTop()).thenReturn(List.of(root));
		when(sidebarService.getLastModify()).thenReturn(new Date(1_000));

		filter.doFilter(request, response, chain);

		verify(response).sendError(eq(HttpServletResponse.SC_FORBIDDEN),
				eq("User " + reader.getUsername() + " not permission"));
		verify(chain, never()).doFilter(request, response);
	}

	@Test
	public void mergesPermissionsForDuplicateUrlPatterns() throws Exception {
		Sidebar first = sidebar("FIRST", "/shared/");
		first.getPermissions().add("SYSTEM_READ");
		Sidebar second = sidebar("SECOND", "/shared/");
		second.getPermissions().add("SYSTEM_ADM");
		User reader = userWithPermission("SYSTEM_READ");
		authenticate(reader);
		when(request.getRequestURI()).thenReturn("/shared/list.do");
		when(request.getContextPath()).thenReturn("");
		when(sidebarService.getTop()).thenReturn(List.of(first, second));
		when(sidebarService.getLastModify()).thenReturn(new Date(1_000));

		filter.doFilter(request, response, chain);

		verify(chain).doFilter(request, response);
		verify(response, never()).sendError(any(Integer.class), any(String.class));
	}

	@Test
	public void reusesCurrentPermissionMapUntilSidebarChanges() throws Exception {
		Sidebar root = sidebar("ROOT", "/reports/");
		root.getPermissions().add("SYSTEM_READ");
		User reader = userWithPermission("SYSTEM_READ");
		authenticate(reader);
		when(request.getRequestURI()).thenReturn("/reports/list.do");
		when(request.getContextPath()).thenReturn(null);
		when(sidebarService.getTop()).thenReturn(List.of(root));
		when(sidebarService.getLastModify()).thenReturn(new Date(1_000));

		filter.doFilter(request, response, chain);
		when(sidebarService.getLastModify()).thenReturn(new Date(1_000));
		filter.doFilter(request, response, chain);

		verify(sidebarService, org.mockito.Mockito.times(3)).getLastModify();
		verify(chain, org.mockito.Mockito.times(2)).doFilter(request, response);
	}

	private static Sidebar sidebar(String code, String pattern) {
		Sidebar sidebar = new Sidebar(code, code, "/" + code);
		sidebar.setPattern(pattern);
		return sidebar;
	}

	private static User userWithPermission(String key) {
		User user = new User("reader");
		user.getPermissions().put(key, new UserPermission(user, key, Permission.Type.SYSTEM));
		return user;
	}

	private static void authenticate(User user) {
		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken(user, "password"));
	}

	private static void setField(Object target, String name, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}
}
