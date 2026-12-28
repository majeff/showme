/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.service.impl.AccountBootstrapServiceImplTest
   Module Description   : 帳號預設資料服務單元測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.support.TransactionOperations;

import cc.macloud.core.account.entity.Group;
import cc.macloud.core.account.entity.Permission;
import cc.macloud.core.account.entity.Role;
import cc.macloud.core.account.service.GroupService;
import cc.macloud.core.account.service.PermissionService;
import cc.macloud.core.account.service.RoleService;
import cc.macloud.core.common.dao.ObjectDao;

/** 驗證權限、角色與群組預設資料初始化契約。 */
public class AccountBootstrapServiceImplTest {
	@Test
	@SuppressWarnings("unchecked")
	public void createsOnlyMissingSystemPermissions() throws Exception {
		PermissionServiceImpl service = new PermissionServiceImpl();
		ObjectDao<Permission> dao = mock(ObjectDao.class);
		service.setDao(dao);
		service.setTransactionOperations(transactionOperations());
		when(dao.get("SYSTEM_USER")).thenReturn(new Permission(PermissionService.LOGIN_KEY, "existing",
				Permission.Type.SYSTEM));
		when(dao.saveOrUpdate(any())).thenAnswer(invocation -> invocation.getArgument(0));

		service.afterPropertiesSet();

		ArgumentCaptor<Permission> saved = ArgumentCaptor.forClass(Permission.class);
		verify(dao).saveOrUpdate(saved.capture());
		assertEquals(PermissionService.ADMIN_KEY, saved.getValue().getKey());
		assertEquals(Permission.Type.SYSTEM, saved.getValue().getType());
	}

	@Test
	@SuppressWarnings("unchecked")
	public void createsAdminRoleWithLoginAndAdminPermissions() throws Exception {
		RoleServiceImpl service = new RoleServiceImpl();
		ObjectDao<Role> dao = mock(ObjectDao.class);
		PermissionService permissions = mock(PermissionService.class);
		Permission login = new Permission(PermissionService.LOGIN_KEY, "登入", Permission.Type.SYSTEM);
		Permission admin = new Permission(PermissionService.ADMIN_KEY, "管理", Permission.Type.SYSTEM);
		service.setDao(dao);
		service.setPermissionService(permissions);
		service.setTransactionOperations(transactionOperations());
		when(dao.get(RoleService.SYSTEM_ADMIN)).thenReturn(null);
		when(permissions.get(PermissionService.LOGIN_KEY, Permission.Type.SYSTEM)).thenReturn(login);
		when(permissions.get(PermissionService.ADMIN_KEY, Permission.Type.SYSTEM)).thenReturn(admin);
		when(dao.saveOrUpdate(any())).thenAnswer(invocation -> invocation.getArgument(0));

		service.afterPropertiesSet();

		ArgumentCaptor<Role> saved = ArgumentCaptor.forClass(Role.class);
		verify(dao).saveOrUpdate(saved.capture());
		assertEquals(RoleService.SYSTEM_ADMIN, saved.getValue().getCode());
		assertTrue(saved.getValue().getPermissions().containsKey(PermissionService.LOGIN_KEY));
		assertTrue(saved.getValue().getPermissions().containsKey(PermissionService.ADMIN_KEY));
	}

	@Test
	@SuppressWarnings("unchecked")
	public void createsSystemGroupWithLoginPermission() throws Exception {
		GroupServiceImpl service = new GroupServiceImpl();
		ObjectDao<Group> dao = mock(ObjectDao.class);
		PermissionService permissions = mock(PermissionService.class);
		Permission login = new Permission(PermissionService.LOGIN_KEY, "登入", Permission.Type.SYSTEM);
		service.setDao(dao);
		service.setPermissionService(permissions);
		service.setTransactionOperations(transactionOperations());
		when(dao.get(GroupService.SYSTEM_GROUP)).thenReturn(null);
		when(permissions.get(PermissionService.LOGIN_KEY, Permission.Type.SYSTEM)).thenReturn(login);
		when(dao.saveOrUpdate(any())).thenAnswer(invocation -> invocation.getArgument(0));

		service.afterPropertiesSet();

		ArgumentCaptor<Group> saved = ArgumentCaptor.forClass(Group.class);
		verify(dao).saveOrUpdate(saved.capture());
		Group group = saved.getValue();
		assertEquals(GroupService.SYSTEM_GROUP, group.getCode());
		assertNotNull(group.getManager());
		assertTrue(group.getRole().getPermissions().containsKey(PermissionService.LOGIN_KEY));
	}

	@Test
	@SuppressWarnings("unchecked")
	public void keepsExistingSystemDefaults() throws Exception {
		GroupServiceImpl groupService = new GroupServiceImpl();
		ObjectDao<Group> groupDao = mock(ObjectDao.class);
		groupService.setDao(groupDao);
		groupService.setPermissionService(mock(PermissionService.class));
		groupService.setTransactionOperations(transactionOperations());
		when(groupDao.get(GroupService.SYSTEM_GROUP)).thenReturn(new Group(GroupService.SYSTEM_GROUP, "系統"));

		groupService.afterPropertiesSet();
		verify(groupDao, never()).saveOrUpdate(any());
	}

	private TransactionOperations transactionOperations() {
		TransactionOperations operations = mock(TransactionOperations.class);
		org.mockito.Mockito.doAnswer(invocation -> {
			java.util.function.Consumer<org.springframework.transaction.TransactionStatus> action = invocation.getArgument(0);
			action.accept(null);
			return null;
		}).when(operations).executeWithoutResult(any());
		return operations;
	}
}
