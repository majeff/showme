/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.service.impl.UserServiceImplTest
   Module Description   : 帳號服務單元測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionOperations;

import cc.macloud.core.account.dao.UserDao;
import cc.macloud.core.account.entity.Group;
import cc.macloud.core.account.entity.Permission;
import cc.macloud.core.account.entity.Role;
import cc.macloud.core.account.entity.User;
import cc.macloud.core.account.service.GroupService;
import cc.macloud.core.account.service.PermissionService;
import cc.macloud.core.account.service.RoleService;
import cc.macloud.core.account.service.UserService;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.TemplateService;
import cc.macloud.core.common.utils.dao.CommonCriteria;
import cc.macloud.core.message.entity.Mail;
import cc.macloud.core.message.service.MailService;

/** 驗證使用者服務的密碼、權限、公司範圍與建立流程。 */
public class UserServiceImplTest {
	private UserServiceImpl service;
	private UserDao dao;
	private PasswordEncoder passwordEncoder;
	private GroupService groupService;
	private PermissionService permissionService;
	private RoleService roleService;
	private TemplateService templateService;
	private MailService mailService;

	@Before
	public void setUp() throws Exception {
		service = new UserServiceImpl();
		dao = mock(UserDao.class);
		passwordEncoder = mock(PasswordEncoder.class);
		groupService = mock(GroupService.class);
		permissionService = mock(PermissionService.class);
		roleService = mock(RoleService.class);
		templateService = mock(TemplateService.class);
		mailService = mock(MailService.class);
		service.setDao(dao);
		service.setPasswordEncoder(passwordEncoder);
		service.setGroupService(groupService);
		service.setTemplateService(templateService);
		service.setMailService(mailService);
		setField(service, "permissionService", permissionService);
		setField(service, "roleService", roleService);
		TransactionOperations transactions = mock(TransactionOperations.class);
		org.mockito.Mockito.doAnswer(invocation -> {
			java.util.function.Consumer<org.springframework.transaction.TransactionStatus> action = invocation.getArgument(0);
			action.accept(null);
			return null;
		}).when(transactions).executeWithoutResult(any());
		service.setTransactionOperations(transactions);
	}

	@Test
	public void createsRandomTwelveCharacterAdminDuringInitialization() throws Exception {
		Group group = group("system");
		Role role = new Role(PermissionService.ADMIN_KEY, "系統管理員", Role.Type.SYSTEM);
		when(dao.get(UserService.ADMIN_LOGIN)).thenReturn(null);
		when(groupService.get(GroupService.SYSTEM_GROUP)).thenReturn(group);
		when(roleService.get(PermissionService.ADMIN_KEY, Role.Type.SYSTEM)).thenReturn(role);
		when(passwordEncoder.encode(any())).thenReturn("encoded-admin");
		when(dao.saveOrUpdate(any())).thenAnswer(invocation -> invocation.getArgument(0));

		service.afterPropertiesSet();

		org.mockito.ArgumentCaptor<User> saved = org.mockito.ArgumentCaptor.forClass(User.class);
		verify(dao).saveOrUpdate(saved.capture());
		assertEquals(UserService.ADMIN_LOGIN, saved.getValue().getLoginId());
		assertTrue(saved.getValue().isNeedChangePassword());
		assertSame(role, saved.getValue().getRoles().stream()
				.filter(value -> value.getType() == Role.Type.SYSTEM).findFirst().orElse(null));
		org.mockito.ArgumentCaptor<String> rawPassword = org.mockito.ArgumentCaptor.forClass(String.class);
		verify(passwordEncoder).encode(rawPassword.capture());
		assertEquals(UserService.ADMIN_PASSWORD_LENGTH, rawPassword.getValue().length());
	}

	@Test
	public void keepsExistingAdminDuringInitialization() throws Exception {
		when(dao.get(UserService.ADMIN_LOGIN)).thenReturn(new User(UserService.ADMIN_LOGIN));

		service.afterPropertiesSet();

		verify(dao, never()).saveOrUpdate(any());
		verify(passwordEncoder, never()).encode(any());
	}

	@Test
	public void validatesPasswordAndLocksAfterMaximumErrors() throws Exception {
		User user = user("jeff");
		user.setErrorCount(1);
		when(passwordEncoder.matches("encoded", "valid")).thenReturn(true);
		when(dao.saveOrUpdate(user)).thenReturn(user);

		assertTrue(service.validatePassword(user, "valid"));
		assertEquals(0, user.getErrorCount());
		verify(dao).saveOrUpdate(user);

		service.setMaxError(2);
		when(passwordEncoder.matches("encoded", "wrong")).thenReturn(false);
		assertFalse(service.validatePassword(user, "wrong"));
		assertFalse(service.validatePassword(user, "wrong"));
		assertFalse(user.isAccountNonLocked());
	}

	@Test
	public void changesPasswordOnlyForEnabledUserAndValidOldPassword() throws Exception {
		assertThrows(CoreException.class, () -> service.changePassword(null, "new", "old"));

		User disabled = user("disabled");
		disabled.setAccountNonLocked(false);
		assertThrows(CoreException.class, () -> service.changePassword(disabled, "new", "old"));

		User user = user("jeff");
		when(passwordEncoder.matches("encoded", "old")).thenReturn(false);
		assertThrows(CoreException.class, () -> service.changePassword(user, "new", "old"));

		when(passwordEncoder.matches("encoded", "old")).thenReturn(true);
		when(passwordEncoder.encode("new")).thenReturn("new-encoded");
		when(dao.saveOrUpdate(user)).thenReturn(user);
		assertSame(user, service.changePassword(user, "new", "old"));
		assertEquals("new-encoded", user.getPassword());
		assertFalse(user.isNeedChangePassword());
	}

	@Test
	public void resetsPermissionsWhenSaving() throws Exception {
		User user = user("jeff");
		Group group = group("TEST");
		user.setGroup(group);
		Permission removed = new Permission("OLD", "old", Permission.Type.OTHER);
		user.getPermissions().put(removed.getName(),
				new cc.macloud.core.account.entity.UserPermission(user, removed.getName(), removed.getType()));
		when(dao.saveOrUpdate(user)).thenReturn(user);

		assertSame(user, service.save(user));
		assertTrue(user.getPermissions().containsKey(group.getRole().getMainPermission().getName()));
		assertFalse(user.getPermissions().containsKey(removed.getName()));
	}

	@Test
	public void createsUserAndSendsGeneratedPassword() throws Exception {
		User user = user("NewUser");
		Group group = group("COMP-A");
		Mail mail = new Mail("subject", "body", null, null);
		service.setCompanyCode("COMP-");
		service.setCharSet("A");
		when(dao.get("NewUser")).thenReturn(null);
		when(groupService.get("COMP-A")).thenReturn(group);
		when(passwordEncoder.encode(any())).thenReturn("encoded-password");
		when(dao.saveOrUpdate(user)).thenReturn(user);
		when(templateService.formatToMail(eq("account/User.create"), any())).thenReturn(mail);

		assertSame(user, service.createUser(user, null, "COMP-A", true));
		assertEquals("newuser", user.getLoginId());
		assertSame(group, user.getGroup());
		assertEquals("encoded-password", user.getPassword());
		verify(mailService).save(mail);
		assertTrue(mail.getTo().contains(user.getEmail()));
	}

	@Test
	public void enforcesCompanyScopeAndDelegatesRoleQueries() throws Exception {
		service.setCompanyCode("COMP");
		CommonCriteria criteria = new CommonCriteria().addRlike("groupName", "OTHER");
		assertNull(service.getListByRole(0, -1, criteria, null, null, null));
		verify(dao, never()).getListPageableByRole(any(), any(), eq(0), eq(-1), any(), any());

		User matching = user("match");
		matching.setGroup(group("COMP-A"));
		matching.setGroupCode("COMP-A");
		when(dao.get("match")).thenReturn(matching);
		assertSame(matching, service.get("match"));

		Role role = new Role("ROLE", "role", Role.Type.SYSTEM);
		cc.macloud.core.account.service.RoleService roleService = mock(cc.macloud.core.account.service.RoleService.class);
		when(roleService.get("ROLE", Role.Type.SYSTEM)).thenReturn(role);
		when(dao.getByRole(role)).thenReturn(Collections.singletonList(matching));
		service.setRoleService(roleService);
		assertEquals(1, service.getByRole("ROLE", Role.Type.SYSTEM, "COMP").size());

		Permission permission = new Permission("P", "permission", Permission.Type.SYSTEM);
		when(permissionService.get("P", Permission.Type.SYSTEM)).thenReturn(permission);
		when(dao.getByPermission(permission)).thenReturn(Collections.singletonList(matching));
		List<User> users = service.getByPermission("P", Permission.Type.SYSTEM, "COMP");
		assertEquals(Collections.singletonList(matching), users);
	}

	@Test
	public void rejectsUnknownUserAndCompanyMismatch() throws Exception {
		assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("missing"));
		service.setCompanyCode("COMP");
		User other = user("other");
		other.setGroup(group("OTHER"));
		other.setGroupCode("OTHER");
		when(dao.get("other")).thenReturn(other);
		assertNull(service.get("other"));
	}

	@Test
	public void resetsSpecifiedAndGeneratedPasswordsAndOptionallySendsMail() throws Exception {
		User specified = user("specified");
		specified.setNameNative("Specified User");
		when(passwordEncoder.encode("secret")).thenReturn("encoded-secret");
		when(dao.saveOrUpdate(specified)).thenReturn(specified);
		assertSame(specified, service.resetPassword(specified, "secret", false));
		assertEquals("encoded-secret", specified.getPassword());
		assertTrue(specified.isNeedChangePassword());
		verify(mailService, never()).save(any());

		User generated = user("generated");
		generated.setNameNative("Generated User");
		service.setCharSet("A");
		Mail mail = new Mail("reset", "body", null, null);
		when(passwordEncoder.encode("AAAAAAAA")).thenReturn("generated-encoded");
		when(dao.saveOrUpdate(generated)).thenReturn(generated);
		when(templateService.formatToMail(eq("account/User.resetPassword"), any())).thenReturn(mail);

		assertSame(generated, service.resetPassword(generated, " ", true));
		assertEquals("generated-encoded", generated.getPassword());
		verify(mailService).save(mail);
		assertTrue(mail.getTo().contains(generated.getEmail()));
	}

	@Test
	public void rejectsDuplicateUserAndMissingGroupDuringCreation() throws Exception {
		service.setCompanyCode("COMP-");
		User user = user("Duplicate");
		assertThrows(CoreException.class, () -> service.createUser(user, "secret", "OTHER", false));

		user.setGroup(group("COMP-A"));
		user.setGroupCode("COMP-A");
		when(dao.get("duplicate")).thenReturn(user);
		assertThrows(CoreException.class, () -> service.createUser(user, "secret", "COMP-A", false));
		verify(groupService, never()).get("COMP-A");

		User missingGroup = user("Missing");
		when(dao.get("missing")).thenReturn(null);
		when(groupService.get("COMP-B")).thenReturn(null);
		assertThrows(CoreException.class, () -> service.createUser(missingGroup, "secret", "COMP-B", false));
	}

	@Test
	public void appliesCompanyScopeAndDelegatesRoleQueriesForListsAndSizes() throws Exception {
		service.setCompanyCode("COMP-");
		List<User> users = Collections.emptyList();
		when(dao.getListPageableByRole(any(), any(), eq(2), eq(5), eq(Role.Type.SYSTEM), eq("ROLE")))
				.thenReturn(users);
		when(dao.getListSizeByRole(any(), eq(Role.Type.SYSTEM), eq("ROLE"))).thenReturn(7);

		assertSame(users, service.getListByRole(2, 5, null, null, Role.Type.SYSTEM, "ROLE"));
		assertEquals(7, service.getListSizeByRole(null, Role.Type.SYSTEM, "ROLE").intValue());
		assertNull(service.getListByRole(0, 10, new CommonCriteria().addRlike("groupName", "OTHER"),
				null, null, null));
		assertNull(service.getListSizeByRole(new CommonCriteria().addRlike("groupName", "OTHER"), null, null));
		verify(dao).getListPageableByRole(any(), any(), eq(2), eq(5), eq(Role.Type.SYSTEM), eq("ROLE"));
		verify(dao).getListSizeByRole(any(), eq(Role.Type.SYSTEM), eq("ROLE"));
	}

	@Test
	public void rejectsSavingUserOutsideCompanyScope() throws Exception {
		service.setCompanyCode("COMP-");
		User user = user("outsider");
		user.setGroup(group("OTHER"));
		user.setGroupCode("OTHER");
		assertThrows(CoreException.class, () -> service.save(user));
		verify(dao, never()).saveOrUpdate(any());
	}

	private User user(String loginId) {
		User user = new User(loginId);
		user.setPassword("encoded");
		user.setEmail(loginId + "@example.com");
		return user;
	}

	private Group group(String code) {
		return new Group(code, code);
	}

	private void setField(Object target, String name, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}
}
