/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.utils.AdminHelperCompleteTest
   Module Description   : 帳號權限工具完整分支測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import cc.macloud.core.account.entity.Group;
import cc.macloud.core.account.entity.Permission;
import cc.macloud.core.account.entity.Role;
import cc.macloud.core.account.entity.User;
import cc.macloud.core.account.entity.UserPermission;
import cc.macloud.core.common.entity.MemberDetails;

/** 以真實 principal 與 entity 驗證權限/角色判斷的所有分支。 */
public class AdminHelperCompleteTest {

	@After
	public void clearContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	public void resolvesAuthenticatedPrincipalTypes() {
		assertNull(AdminHelper.getUserDetails());
		assertNull(AdminHelper.getMemberDetails());
		assertNull(AdminHelper.getUser());

		authenticate("plain");
		assertNull(AdminHelper.getUserDetails());
		assertNull(AdminHelper.getMemberDetails());
		assertNull(AdminHelper.getUser());

		MemberDetails member = new MemberDetails("member");
		authenticate(member);
		assertNull(AdminHelper.getUserDetails());
		assertSame(member, AdminHelper.getMemberDetails());
		assertNull(AdminHelper.getUser());

		User user = new User("user");
		authenticate(user);
		assertSame(user, AdminHelper.getUserDetails());
		assertSame(user, AdminHelper.getUser());
		assertNull(AdminHelper.getMemberDetails());
	}

	@Test
	public void checksContextPermissionsIncludingAdmin() {
		SecurityContextHolder.setContext(SecurityContextHolder.createEmptyContext());
		assertFalse(AdminHelper.hasPermission("READ"));
		assertFalse(AdminHelper.hasPermission((String) null));
		authenticate("plain");
		assertFalse(AdminHelper.hasPermission("READ"));

		User reader = userWithPermission("READ");
		authenticate(reader);
		assertTrue(AdminHelper.hasPermission("READ,WRITE"));
		assertFalse(AdminHelper.hasPermission("WRITE"));
		assertTrue(AdminHelper.hasPermissions(reader, "READ"));
		assertFalse(AdminHelper.hasPermissions(reader, null));

		User admin = userWithPermission("SYSTEM_ADM");
		authenticate(admin);
		assertTrue(AdminHelper.hasPermission("ANY"));
		assertTrue(AdminHelper.hasPermissions(admin, null));
	}

	@Test
	public void checksUserPermissionAndRoleVariants() {
		User exact = userWithPermission("READ");
		assertTrue(AdminHelper.hasPermission(exact, "READ"));
		assertFalse(AdminHelper.hasPermission(exact, "WRITE"));
		assertTrue(AdminHelper.hasPermission(exact, "READ", Permission.Type.OTHER) == false);
		assertFalse(AdminHelper.hasPermission(exact, "WRITE", Permission.Type.OTHER));

		User typed = userWithPermission("SYSTEM_READ");
		assertTrue(AdminHelper.hasPermission(typed, "READ", Permission.Type.SYSTEM));
		User admin = userWithPermission("SYSTEM_ADM");
		assertTrue(AdminHelper.hasPermission(admin, "MISSING"));
		assertTrue(AdminHelper.hasPermission(admin, "MISSING", Permission.Type.SYSTEM));

		assertFalse(AdminHelper.hasRole("READ", Role.Type.GROUP));
		User roleUser = new User("role-user");
		roleUser.getRoles().add(new Role("READ", "read", Role.Type.GROUP));
		assertTrue(AdminHelper.hasRole(roleUser, "READ", Role.Type.GROUP));
		assertFalse(AdminHelper.hasRole(roleUser, "WRITE", Role.Type.GROUP));

		authenticate(roleUser);
		assertTrue(AdminHelper.hasRole("READ", Role.Type.GROUP));
		assertFalse(AdminHelper.hasRole("MISSING", Role.Type.SYSTEM));
		roleUser.getRoles().add(new Role("ADM", "admin", Role.Type.SYSTEM));
		assertTrue(AdminHelper.hasRole(roleUser, "MISSING", Role.Type.SYSTEM));
		assertTrue(AdminHelper.hasRole("MISSING", Role.Type.SYSTEM));
	}

	@Test
	public void resolvesGroupLastNameAndSingleton() {
		assertEquals("", AdminHelper.getGroupLastName(null));
		assertEquals("A", AdminHelper.getGroupLastName(new Group("A", "a")));
		assertEquals("C", AdminHelper.getGroupLastName(new Group("A.B.C", "c")));
		assertSame(AdminHelper.getInstance(), AdminHelper.getInstance());
	}

	private static User userWithPermission(String key) {
		User user = new User("user-" + key);
		user.getPermissions().put(key, new UserPermission(user, key, Permission.Type.SYSTEM));
		return user;
	}

	private static void authenticate(Object principal) {
		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken(principal, "password"));
	}
}
