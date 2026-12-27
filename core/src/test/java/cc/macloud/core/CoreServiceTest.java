/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.CoreServiceTest
   Module Description   : Core 服務測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.BeforeClass;
import org.junit.Test;
import org.springframework.orm.jpa.SharedEntityManagerCreator;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import cc.macloud.core.account.dao.impl.UserDaoImpl;
import cc.macloud.core.account.entity.Group;
import cc.macloud.core.account.entity.Permission;
import cc.macloud.core.account.entity.Role;
import cc.macloud.core.account.entity.Sidebar;
import cc.macloud.core.account.entity.User;
import cc.macloud.core.account.service.GroupService;
import cc.macloud.core.account.service.PermissionService;
import cc.macloud.core.account.service.RoleService;
import cc.macloud.core.account.service.SidebarService;
import cc.macloud.core.account.service.UserService;
import cc.macloud.core.common.entity.Menu;
import cc.macloud.core.common.dao.impl.JpaObjectDaoImpl;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.MenuService;
import cc.macloud.core.common.service.ThreadService;
import cc.macloud.core.common.utils.SpringCommonTest;
import cc.macloud.core.common.utils.StringUtils;
import cc.macloud.core.common.utils.dao.CommonCriteria;
import cc.macloud.core.message.entity.Mail;
import cc.macloud.core.message.service.MailService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

/**
 * @author jeffma
 *
 */
public class CoreServiceTest extends SpringCommonTest {

	/**
	 * @throws java.lang.Exception
	 */
	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		configCtx();
		seedCoreData();
	}

	private static void seedCoreData() {
		PermissionService permissionService = ctx.getBean(PermissionService.class);
		Permission permission = permissionService.get("USER", Permission.Type.SYSTEM);
		if (permission == null) {
			permission = permissionService.save(new Permission("USER", "可登入會員", Permission.Type.SYSTEM));
		}

		GroupService groupService = ctx.getBean(GroupService.class);
		Group group = groupService.get("A-00-000-000");
		if (group == null) {
			group = new Group("A-00-000-000", "系統");
			group.getRole().addPermission(permission);
			groupService.save(group);
		}

		UserService userService = ctx.getBean(UserService.class);
		if (userService.get("h2-fixture") == null) {
			userService.createUser(new User("h2-fixture"), "12345678", "A-00-000-000", false);
		}

		MenuService menuService = ctx.getBean(MenuService.class);
		if (menuService.get("H2_FIXTURE") == null) {
			Menu menu = new Menu("H2_FIXTURE", "H2 fixture");
			menu.addOption("BASE", "base");
			menuService.save(menu);
		}
	}

	/**
	 * 驗證查詢參數、分頁、對照表與交易回滾。
	 *
	 * @throws Exception 初始化資料存取物件失敗時拋出
	 */
	@Test
	public void testJpaCriteriaAndRollback() throws Exception {
		EntityManagerFactory factory = ctx.getBean(EntityManagerFactory.class);
		EntityManager entityManager = SharedEntityManagerCreator.createSharedEntityManager(factory);
		JpaObjectDaoImpl<Permission> dao = new JpaObjectDaoImpl<>(Permission.class.getName());
		dao.setEntityManagerFactory(factory);
		TransactionTemplate transaction = new TransactionTemplate(ctx.getBean(PlatformTransactionManager.class));
		transaction.executeWithoutResult(status -> {
			dao.saveOrUpdate(new Permission("DAO_TEST_A", "first", Permission.Type.OTHER));
			dao.saveOrUpdate(new Permission("DAO_TEST_B", "second", Permission.Type.OTHER));
			entityManager.flush();

			CommonCriteria criteria = new CommonCriteria()
					.addEq("type", Permission.Type.OTHER)
					.addRlike("key", "DAO_TEST_")
					.addIn("key", Arrays.<Serializable>asList("DAO_TEST_A", "DAO_TEST_B"));
			assertEquals(2, dao.getListSize(criteria).intValue());
			assertEquals(2, dao.getListPageable(criteria, null, 0, -1).size());
			assertEquals(1, dao.getListPageable(criteria, null, 0, 1).size());
			assertEquals("DAO_TEST_A", dao.getMap("key", criteria, null).get("DAO_TEST_A").getKey());
			assertTrue(dao.getList(null, null).size() >= 2);
			assertTrue(dao.getList(new CommonCriteria(), null).size() >= 2);
			assertTrue(dao.getList(new CommonCriteria().addEq("description", null), null).isEmpty());
			assertTrue(dao.getList(new CommonCriteria().addNe("description", null), null).size() >= 2);
			status.setRollbackOnly();
		});
		assertNull(dao.get("OTHER_DAO_TEST_A"));
	}

	/**
	 * 驗證角色類型、代碼與其他條件同時篩選使用者。
	 *
	 * @throws Exception 初始化資料存取物件失敗時拋出
	 */
	@Test
	public void testJpaAdditionalQueryAndDeletePaths() throws Exception {
		EntityManagerFactory factory = ctx.getBean(EntityManagerFactory.class);
		JpaObjectDaoImpl<Permission> dao = new JpaObjectDaoImpl<>(Permission.class.getName());
		dao.setEntityManagerFactory(factory);
		TransactionTemplate transaction = new TransactionTemplate(ctx.getBean(PlatformTransactionManager.class));

		transaction.executeWithoutResult(status -> {
			Permission first = dao.saveOrUpdate(new Permission("DAO_EXTRA_A", "first", Permission.Type.OTHER));
			Permission second = dao.saveOrUpdate(new Permission("DAO_EXTRA_B", "second", Permission.Type.OTHER));
			Permission third = dao.saveOrUpdate(new Permission("DAO_EXTRA_C", "third", Permission.Type.OTHER));
			dao.flush();

			dao.delete(null);
			assertEquals("first", dao.getSingle("key", "DAO_EXTRA_A").getDescription());
			assertEquals("first", dao.getSingle(new CommonCriteria().addEq("key", "DAO_EXTRA_A"), null)
					.getDescription());
			assertEquals(3, dao.getList(new CommonCriteria().addRlike("key", "DAO_EXTRA_"), null).size());
			assertThrows(cc.macloud.core.common.exception.CoreException.class,
					() -> dao.getMap("missingProperty", new CommonCriteria().addEq("key", "DAO_EXTRA_A"), null));

			dao.deleteBatch(Arrays.asList(first, second));
			assertEquals(1, dao.getListSize(new CommonCriteria().addRlike("key", "DAO_EXTRA_")).intValue());
			assertEquals(1, dao.deleteByAttributes(new CommonCriteria().addEq("key", "DAO_EXTRA_C")));
			assertEquals(0, dao.getListSize(new CommonCriteria().addRlike("key", "DAO_EXTRA_")).intValue());
			dao.deleteByPK(null);
			assertThrows(UnsupportedOperationException.class,
					() -> dao.executeUpdate("unsupported", Map.of()));
			assertThrows(UnsupportedOperationException.class,
					() -> dao.getAttributes(new String[] { "key" }, null, null));
			assertThrows(UnsupportedOperationException.class,
					() -> dao.getAttributesPageable(new String[] { "key" }, null, null, 0, 1));
			status.setRollbackOnly();
		});
	}

	@Test
	public void testJpaDetachedMergeDeleteAndBatchRollback() throws Exception {
		EntityManagerFactory factory = ctx.getBean(EntityManagerFactory.class);
		JpaObjectDaoImpl<Permission> dao = new JpaObjectDaoImpl<>(Permission.class.getName());
		dao.setEntityManagerFactory(factory);
		TransactionTemplate transaction = new TransactionTemplate(ctx.getBean(PlatformTransactionManager.class));

		Permission managed = transaction.execute(status -> dao.saveOrUpdate(
				new Permission("DAO_MERGE", "before", Permission.Type.OTHER)));
		managed.setDescription("after");
		Permission merged = transaction.execute(status -> dao.update(managed));
		assertEquals("after", merged.getDescription());

		transaction.executeWithoutResult(status -> {
			dao.saveOrUpdateBatch(Arrays.asList(
					new Permission("DAO_BATCH_A", "batch-a", Permission.Type.OTHER),
					new Permission("DAO_BATCH_B", "batch-b", Permission.Type.OTHER)));
			dao.flush();
			assertEquals(2, dao.getList(new CommonCriteria().addRlike("key", "DAO_BATCH_"), null).size());
			dao.deleteByPK(merged.getName());
			dao.flush();
			assertNull(dao.get(merged.getName()));
			status.setRollbackOnly();
		});
		assertNotNull(dao.get(merged.getName()));
		assertEquals(0, dao.getListSize(new CommonCriteria().addRlike("key", "DAO_BATCH_")).intValue());
		transaction.executeWithoutResult(status -> dao.deleteByPK(merged.getName()));
	}

	/**
	 * 驗證角色類型、代碼與其他條件同時篩選使用者。
	 *
	 * @throws Exception 初始化資料存取物件失敗時拋出
	 */
	@Test
	public void testJpaRoleQueryParameters() throws Exception {
		EntityManagerFactory factory = ctx.getBean(EntityManagerFactory.class);
		EntityManager entityManager = SharedEntityManagerCreator.createSharedEntityManager(factory);
		UserDaoImpl dao = new UserDaoImpl();
		dao.setEntityManagerFactory(factory);
		TransactionTemplate transaction = new TransactionTemplate(ctx.getBean(PlatformTransactionManager.class));
		transaction.executeWithoutResult(status -> {
			Group group = new Group("DAO_TEST", "test");
			entityManager.persist(group);
			Role role = group.getRole();
			Role managerRole = group.getManager();
			User user = new User("dao-test-user");
			user.setPassword("test");
			user.setGroup(group);
			user.getRoles().add(role);
			user.getRoles().add(managerRole);
			entityManager.persist(user);
			entityManager.flush();

			CommonCriteria criteria = new CommonCriteria().addEq("loginId", "dao-test-user");
			assertEquals(1, dao.getByRole(role).size());
			assertEquals(1, dao.getListPageableByRole(criteria, new String[] { "loginId asc" }, 0, -1,
					Role.Type.GROUP, "DAO_TEST").size());
			assertEquals(1, dao.getListSizeByRole(criteria, Role.Type.GROUP, "DAO_TEST").intValue());
			assertEquals(1, dao.getListPageableByRole(criteria, null, 0, -1,
					Role.Type.MANAGER, "DAO_TEST").size());
			assertEquals(1, dao.getListSizeByRole(criteria, Role.Type.MANAGER, "DAO_TEST").intValue());
			assertEquals(0, dao.getListSizeByRole(criteria, Role.Type.MANAGER, "MISSING").intValue());
			assertEquals(1, dao.getListPageableByRole(criteria, null, 0, 1, Role.Type.GROUP, null).size());
			assertEquals(1, dao.getListPageableByRole(criteria, null, 0, -1, null, "DAO_TEST").size());
			assertTrue(dao.getListPageableByRole(null, new String[] { "loginId asc" }, 0, -1,
					Role.Type.GROUP, null).size() >= 1);
			assertTrue(dao.getListSizeByRole(null, null, null).intValue() >= 1);
			assertThrows(CoreException.class,
					() -> dao.getListPageableByRole(criteria, null, -1, -1, null, null));
			status.setRollbackOnly();
		});
	}

	/**
	 * Test method for
	 * {@link cc.macloud.core.account.service.UserService#createUser(cc.macloud.core.account.entity.User, java.lang.String, java.lang.String, boolean)}
	 * .
	 */
	@Test
	public void testCRUDUser() {
		GroupService groupService = ctx.getBean(GroupService.class);
		Group g = groupService.get("TEST");
		if (g == null) {
			g = new Group("TEST", "測試1");
			groupService.save(g);
		}

		UserService userService = ctx.getBean(UserService.class);
		User user = userService.createUser(new User("test01"), "12345678", "TEST", false);
		assertNotNull(userService.get("test01"));
		userService.delete(user);
		assertNull(userService.get("test01"));
	}

	@Test
	public void testCUser() {
		assertNotNull(ctx.getBean(PermissionService.class).get("USER", Permission.Type.SYSTEM));
		assertNotNull(ctx.getBean(GroupService.class).get("A-00-000-000"));
		assertNotNull(ctx.getBean(UserService.class).get("h2-fixture"));
		assertNotNull(ctx.getBean(MenuService.class).get("H2_FIXTURE"));
	}

	@Test
	public void testCRUDPermission() {
		PermissionService permissionService = ctx.getBean(PermissionService.class);
		Permission permission = permissionService.save(
				new Permission("TEST2", "測試2", Permission.Type.OTHER));
		assertNotNull(permissionService.get("TEST2", Permission.Type.OTHER));

		permission.setDescription("測試測試");
		permission = permissionService.save(permission);
		assertEquals("測試測試", permissionService.get("TEST2", Permission.Type.OTHER).getDescription());

		permissionService.delete(permission);
		assertNull(permissionService.get("TEST2", Permission.Type.OTHER));
	}

	@Test
	public void testPermissionDeletePolicyWithH2Wiring() {
		PermissionService service = ctx.getBean(PermissionService.class);
		Permission protectedPermission = service.save(
				new Permission("H2_DELETE_PROTECTED", "protected", Permission.Type.SYSTEM));
		assertThrows(cc.macloud.core.common.exception.CoreException.class,
				() -> service.delete(protectedPermission));
		assertNotNull(service.get("H2_DELETE_PROTECTED", Permission.Type.SYSTEM));

		Permission other = service.save(new Permission("H2_DELETE_OTHER", "other", Permission.Type.OTHER));
		service.delete(other);
		assertNull(service.get("H2_DELETE_OTHER", Permission.Type.OTHER));
	}

	@Test
	public void testCRUDSidebar() {
		SidebarService service = ctx.getBean(SidebarService.class);
		Sidebar obj = service.get("0000");
		// if (obj != null) {
		// obj = new Sidebar("0000", "測試", "/");
		// obj.getPermissions().add("SYSTEM_USR");
		// service.save(obj);
		// }
		obj = service.get("Y000");
		if (obj == null) {
			obj = new Sidebar("Y000", "系統管理", "/");
			obj.getPermissions().add("SYSTEM_USR");
			Sidebar child = null;
			child = new Sidebar("Y100", "公告管理", "/content/content/list/COMP_ANNOUNCE.do");
			obj.addChild(child);
			child = new Sidebar("Y200", "帳號管理", "/account/user/list.do");
			obj.addChild(child);
			service.save(obj);
		}
		obj = service.get("Z000");
		if (obj != null) {
			obj = new Sidebar("Z000", "登出", "/j_spring_security_logout");
			obj.getPermissions().add("SYSTEM_USR");
			service.save(obj);
		}
	}

	@Test
	public void testCRUDRole() {
		RoleService roleService = ctx.getBean(RoleService.class);
		Role r = new Role("TEST1", "測試1", Role.Type.OTHER);
		r = roleService.save(r);
		logger.debug("role:{}", StringUtils.toJSON(r));

		r.setDescription("測試測試");
		r = roleService.save(r);
		logger.debug("role:{}", StringUtils.toJSON(r));

		PermissionService permissionService = ctx.getBean(PermissionService.class);
		Permission p = permissionService.get("TEST1");
		if (p == null) {
			p = new Permission("TEST1", "測試1", Permission.Type.OTHER);
			p = permissionService.save(p);
		}
		r.getPermissions().put("TEST1", p);
		r = roleService.save(r);
		logger.debug("role:{}", StringUtils.toJSON(r));

		r.getPermissions().remove("TEST1");
		r = roleService.save(r);
		logger.debug("role:{}", StringUtils.toJSON(r));

		roleService.delete(r);
	}

	@Test
	public void testCRUDGroup() {
		GroupService groupService = ctx.getBean(GroupService.class);
		Group g = new Group("TEST1", "測試1");
		g = groupService.save(g);
		logger.debug("group:{}", StringUtils.toJSON(g));

		g.setDescription("測試測試");
		g = groupService.save(g);
		logger.debug("group:{}", StringUtils.toJSON(g));

		groupService.delete(g);
	}

	@Test
	public void testCRUDMenu() {
		MenuService menuService = ctx.getBean(MenuService.class);
		Menu m = new Menu("TEST", "測試");
		m = menuService.save(m);
		logger.debug("menu:{}", m);

		m.setDescription("測試測試");
		m = menuService.save(m);
		logger.debug("menu:{}", m);

		m.addOption("OPT1", "測試OPT1");
		m = menuService.save(m);
		logger.debug("menu:{}", m);

		m.getOptions().values().iterator().next().setMemo1("OPT1 meno1");
		m.addOption("OPT2", "測試OPT2");
		m = menuService.save(m);
		logger.debug("menu:{}", m);

		m.getOptions().remove("OPT1");
		m = menuService.save(m);
		logger.debug("menu:{}", m);

		menuService.delete(m);
	}

	@Test
	public void testCMail() {
		MailService mailService = ctx.getBean(MailService.class);
		Mail m = new Mail("主旨", "這是什麼鬼", "jeffma0521@gmail.com", null);
		m.getAttachments().put("test.txt", "file://c:/test.txt");
		m.getInlines().put("icon12345", "http://tw.yahoo.com/icon.jpg");
		mailService.save(m);
	}

	@Test
	public void testThread() {
		ThreadService threadService = ctx.getBean(ThreadService.class);
		threadService.setTimeout(5);
		for (int i = 0; i < 10; i++) {
			int sleep = ThreadLocalRandom.current().nextInt(12);
			threadService.executeInBackground(new TestSleepJob("job" + i, sleep));
		}
		for (int i = 0; i < 12; i++) {
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			threadService.showInfo();
		}
	}

	/**
	 * Test method for
	 * {@link cc.macloud.core.account.service.UserService#getByRole(java.lang.String, cc.macloud.core.account.entity.Role.Type, java.lang.String)}
	 * .
	 */
	@Test
	public void testGetByRole() {
		UserService service = ctx.getBean(UserService.class);
		assertEquals(0, service.getByRole("DAO_ROLE_MISSING", Role.Type.OTHER, null).size());
	}

	/**
	 * Test method for
	 * {@link cc.macloud.core.account.service.UserService#getByPermission(java.lang.String, cc.macloud.core.account.entity.Permission.Type, java.lang.String)}
	 * .
	 */
	@Test
	public void testGetByPermission() {
		UserService service = ctx.getBean(UserService.class);
		assertTrue(service.getByPermission("MISSING", Permission.Type.OTHER, null).isEmpty());
	}

	/**
	 * Test method for
	 * {@link cc.macloud.core.account.service.UserService#getByGroup(java.lang.String)}
	 * .
	 */
	@Test
	public void testGetByGroup() {
		UserService service = ctx.getBean(UserService.class);
		assertTrue(service.getByGroup("MISSING").isEmpty());
	}

	/**
	 * Test method for
	 * {@link cc.macloud.core.account.service.UserService#getRandPassword()}.
	 */
	@Test
	public void testGetRandPassword() {
		UserService service = ctx.getBean(UserService.class);
		String password = service.getRandPassword();
		assertEquals(8, password.length());
		assertTrue(password.matches("[23456789abcdefghijkmnpqrstuvwxyzABCDEFGHIJKMNPQRSTUVWXYZ]+"));
	}

	/**
	 * Test method for
	 * {@link cc.macloud.core.account.service.UserService#getListByRole(int, int, cc.macloud.core.common.dao.impl.CommonCriteria, java.lang.String[], cc.macloud.core.account.entity.Role.Type, java.lang.String)}
	 * .
	 */
	@Test
	public void testGetListByRole() {
		UserService service = ctx.getBean(UserService.class);
		assertTrue(service.getListByRole(0, -1, new CommonCriteria().addEq("loginId", "missing"), null,
				Role.Type.OTHER, "MISSING").isEmpty());
	}

	/**
	 * Test method for
	 * {@link cc.macloud.core.account.service.UserService#getListSizeByRole(cc.macloud.core.common.dao.impl.CommonCriteria, cc.macloud.core.account.entity.Role.Type, java.lang.String)}
	 * .
	 */
	@Test
	public void testGetListSizeByRole() {
		UserService service = ctx.getBean(UserService.class);
		assertEquals(0, service.getListSizeByRole(
				new CommonCriteria().addEq("loginId", "missing"), Role.Type.OTHER, "MISSING").intValue());
	}

}
