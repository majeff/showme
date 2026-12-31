/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.event.service.impl.BatchEventServiceImplTest
   Module Description   : 測試服務、資料存取與 Web 行為
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.event.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import cc.macloud.core.account.entity.Permission;
import cc.macloud.core.account.entity.User;
import cc.macloud.core.account.entity.UserPermission;
import cc.macloud.core.common.dao.ObjectDao;
import cc.macloud.core.common.entity.Menu;
import cc.macloud.core.common.entity.Option;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.DomainService;
import cc.macloud.core.common.service.MenuService;
import cc.macloud.core.common.service.ThreadService;
import cc.macloud.core.event.batch.UpdateEventJob;
import cc.macloud.core.event.entity.BatchDetail;
import cc.macloud.core.event.entity.BatchEvent;

/** 驗證批次事件服務的執行狀態與明細協調。 */
public class BatchEventServiceImplTest {
	private BatchEventServiceImpl service;
	private ObjectDao<BatchEvent> eventDao;
	private ObjectDao<BatchDetail> detailDao;
	private ThreadService threadService;
	private MenuService menuService;

	@Before
	@SuppressWarnings("unchecked")
	public void setUp() {
		service = new BatchEventServiceImpl();
		eventDao = mock(ObjectDao.class);
		detailDao = mock(ObjectDao.class);
		threadService = mock(ThreadService.class);
		menuService = mock(MenuService.class);
		service.setDao(eventDao);
		service.setDetailDao(detailDao);
		service.setThreadService(threadService);
		service.setMenuService(menuService);
	}

	@After
	public void clearSecurityContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	public void cachesJobMenu() throws Exception {
		Menu menu = new Menu("BatchEvent.name", "batch");
		when(menuService.get("BatchEvent.name")).thenReturn(menu);

		assertSame(menu, service.getJobMenu());
		assertSame(menu, service.getJobMenu());
		verify(menuService).get("BatchEvent.name");
	}

	@Test
	public void executesSuccessfulAndEmptyHqlUpdates() throws Exception {
		BatchEvent event = event("HQL:update Entity set value = :dataKey");
		BatchDetail detail = new BatchDetail(event);
		detail.setDataKey("key");
		when(eventDao.executeUpdate(eq(event.getExecuteService()), any())).thenReturn(1);

		service.executeJob(detail);
		assertTrue(detail.getExecuteStatus());

		when(eventDao.executeUpdate(eq(event.getExecuteService()), any())).thenReturn(0);
		service.executeJob(detail);
		assertFalse(detail.getExecuteStatus());
		verify(detailDao, org.mockito.Mockito.times(2)).saveOrUpdate(detail);
	}

	@Test(expected = IllegalArgumentException.class)
	public void rejectsInvalidExecutionTypeDuringConfiguration() {
		event("INVALID:update");
	}

	@Test
	public void queriesAndMutatesDetails() throws Exception {
		BatchDetail first = new BatchDetail();
		first.addDataOld("name", "old");
		first.addDataNew("name", "new");
		when(detailDao.getList(any(), eq(new String[] { "dataKey desc" }))).thenReturn(Collections.singletonList(first));

		assertEquals(1, service.getDetails("batch").size());
		service.saveOrUpdateDetails(Collections.singletonList(first));
		service.deleteDetails(Collections.singletonList(first));
		verify(detailDao).saveOrUpdateBatch(Collections.singletonList(first));
		verify(detailDao).deleteBatch(Collections.singletonList(first));
	}

	@Test
	public void finishesOrFailsBatchAccordingToPendingDetails() throws Exception {
		BatchEvent event = event("HQL:update Entity");
		event.setUuid("event");
		when(eventDao.get("event")).thenReturn(event);
		when(detailDao.getList(any(), any())).thenReturn(Collections.emptyList());
		when(eventDao.saveOrUpdate(event)).thenReturn(event);

		service.updateBatchEvent("event", true);
		assertEquals(BatchEvent.Status.END, event.getStatus());

		BatchDetail detail = new BatchDetail();
		when(detailDao.getList(any(), any())).thenReturn(Arrays.asList(detail));
		service.updateBatchEvent("event", true);
		assertEquals(BatchEvent.Status.FAIL, event.getStatus());
		assertFalse(detail.getExecuteStatus());
	}

	@Test
	public void enforcesBatchOwnerAndAllowsSystemAdmin() throws Exception {
		BatchEvent event = event("HQL:update Entity");
		event.setUuid("event");
		setField(event, "modifyDate", new Date());
		when(eventDao.get("event")).thenReturn(event);
		authenticate(new User("intruder"));

		assertThrows(CoreException.class, () -> service.get("event"));
		assertThrows(CoreException.class, () -> service.save(event));
		assertThrows(CoreException.class, () -> service.delete(event));
		verify(detailDao, org.mockito.Mockito.never()).deleteBatch(any());

		User admin = new User("admin");
		admin.getPermissions().put("SYSTEM_ADM",
				new UserPermission(admin, "SYSTEM_ADM", Permission.Type.SYSTEM));
		authenticate(admin);
		assertSame(event, service.get("event"));
	}

	@Test
	public void allowsOwnerToDeleteWithDetailCleanup() throws Exception {
		BatchEvent event = event("HQL:update Entity");
		event.setUuid("event");
		setField(event, "modifyDate", new Date());
		when(detailDao.getList(any(), any())).thenReturn(Collections.emptyList());
		authenticate(new User("jeffma"));

		service.delete(event);

		verify(detailDao).deleteBatch(Collections.emptyList());
		verify(eventDao).delete(event);
	}

	@Test
	public void reschedulesWhileWorkRemains() throws Exception {
		BatchEvent event = event("HQL:update Entity");
		event.setUuid("event");
		when(eventDao.get("event")).thenReturn(event);
		when(detailDao.getListSize(any())).thenReturn(1L);

		service.updateBatchEvent("event", false);
		verify(threadService).scheduleInBackground(any(UpdateEventJob.class), eq(60L));
	}

	@Test
	public void finishesCompletedBatchAndIgnoresRescheduleFailure() throws Exception {
		BatchEvent event = event("HQL:update Entity");
		event.setUuid("event");
		when(eventDao.get("event")).thenReturn(event);
		when(eventDao.saveOrUpdate(event)).thenReturn(event);
		when(detailDao.getListSize(any())).thenReturn(0L, 1L);

		service.updateBatchEvent("event", false);
		assertEquals(BatchEvent.Status.END, event.getStatus());
		org.mockito.Mockito.doThrow(new IllegalStateException("scheduler down"))
				.when(threadService).scheduleInBackground(any(UpdateEventJob.class), eq(60L));
		service.updateBatchEvent("event", false);
		verify(eventDao).saveOrUpdate(event);
		verify(threadService).scheduleInBackground(any(UpdateEventJob.class), eq(60L));
	}

	@Test
	public void recoversQueuedEventsDuringInitialization() throws Exception {
		BatchEvent queued = event("HQL:update Entity");
		queued.setUuid("queued");
		when(eventDao.getListPageable(any(), any(), eq(0), eq(-1))).thenReturn(Collections.singletonList(queued));
		when(eventDao.get("queued")).thenReturn(queued);
		when(detailDao.getList(any(), any())).thenReturn(Collections.emptyList());
		when(eventDao.saveOrUpdate(queued)).thenReturn(queued);

		service.afterPropertiesSet();
		assertEquals(BatchEvent.Status.END, queued.getStatus());
		verify(eventDao).saveOrUpdate(queued);
	}

	@Test
	public void rejectsBatchThatIsNotFinished() throws Exception {
		BatchEvent event = event("HQL:update Entity");
		event.setStatus(BatchEvent.Status.QUEUE);
		when(eventDao.get("event")).thenReturn(event);
		assertThrows(CoreException.class, () -> service.addBatch("event"));
		verify(threadService, org.mockito.Mockito.never()).executeInBackground(any());
	}

	@Test
	public void reportsMissingContextServiceAndInvocationFailure() throws Exception {
		BatchEvent event = event("CTX:missingService.save");
		BatchDetail detail = new BatchDetail(event);
		detail.setDataKey("jeff");
		ApplicationContext context = mock(ApplicationContext.class);
		when(context.getBean("missingService")).thenThrow(new IllegalStateException("bean not found"));
		service.setApplicationContext(context);

		service.executeJob(detail);
		assertFalse(detail.getExecuteStatus());
		assertTrue(detail.getFailMessage().contains("bean not found"));

		BatchEvent missingMethod = event("CTX:userService.missingMethod");
		BatchDetail invocation = new BatchDetail(missingMethod);
		invocation.setDataKey("jeff");
		DomainService targetService = mock(DomainService.class);
		when(context.getBean("userService")).thenReturn(targetService);
		when(targetService.get("jeff")).thenReturn(new cc.macloud.core.account.entity.User("jeff"));
		service.executeJob(invocation);
		assertFalse(invocation.getExecuteStatus());
		assertTrue(invocation.getFailMessage() != null);
		assertTrue(!invocation.getFailMessage().isBlank());
		verify(detailDao).saveOrUpdate(detail);
		verify(detailDao).saveOrUpdate(invocation);
	}

	@Test
	public void executesContextCreateAndDeleteOperations() throws Exception {
		DomainService targetService = mock(DomainService.class);
		ApplicationContext context = mock(ApplicationContext.class);
		when(context.getBean("userService")).thenReturn(targetService);
		service.setApplicationContext(context);

		BatchEvent create = event("CTX:userService.save", BatchEvent.Type.CREATE);
		BatchDetail createDetail = new BatchDetail(create);
		createDetail.addDataNew("nameNative", "Created User");
		service.executeJob(createDetail);
		assertTrue(createDetail.getExecuteStatus());
		org.mockito.ArgumentCaptor<cc.macloud.core.account.entity.User> created =
				org.mockito.ArgumentCaptor.forClass(cc.macloud.core.account.entity.User.class);
		verify(targetService).save(created.capture());
		assertEquals("Created User", created.getValue().getNameNative());

		BatchEvent delete = event("CTX:userService.delete", BatchEvent.Type.DELETE);
		BatchDetail deleteDetail = new BatchDetail(delete);
		deleteDetail.setDataKey("remove-user");
		cc.macloud.core.account.entity.User existing = new cc.macloud.core.account.entity.User("remove-user");
		when(targetService.get("remove-user")).thenReturn(existing);
		service.executeJob(deleteDetail);
		assertTrue(deleteDetail.getExecuteStatus());
		verify(targetService).delete(existing);
	}

	@Test
	public void fallsBackToLongContextKey() throws Exception {
		BatchEvent event = event("CTX:userService.save");
		BatchDetail detail = new BatchDetail(event);
		detail.setDataKey("42");
		detail.addDataOld("nameNative", "42");
		detail.addDataNew("nameNative", "43");
		cc.macloud.core.account.entity.User user = new cc.macloud.core.account.entity.User("42");
		DomainService targetService = mock(DomainService.class);
		ApplicationContext context = mock(ApplicationContext.class);
		when(context.getBean("userService")).thenReturn(targetService);
		when(targetService.get("42")).thenThrow(new IllegalArgumentException("not string key"));
		when(targetService.get(42L)).thenReturn(user);
		service.setApplicationContext(context);

		service.executeJob(detail);

		assertTrue(detail.getExecuteStatus());
		verify(targetService).get(42L);
	}

	@Test
	public void queuesDetailsAndIgnoresSchedulingFailures() throws Exception {
		BatchEvent event = event("HQL:update Entity");
		event.setUuid("event");
		event.setStatus(BatchEvent.Status.FINISH);
		BatchDetail first = new BatchDetail(event);
		BatchDetail second = new BatchDetail(event);
		when(eventDao.get("event")).thenReturn(event);
		when(eventDao.saveOrUpdate(event)).thenReturn(event);
		when(detailDao.getList(any(), any())).thenReturn(Arrays.asList(first, second));
		org.mockito.Mockito.doThrow(new IllegalStateException("queue down"))
				.doNothing().when(threadService).executeInBackground(any());
		org.mockito.Mockito.doThrow(new IllegalStateException("scheduler down"))
				.when(threadService).scheduleInBackground(any(UpdateEventJob.class), eq(60L));

		assertEquals(2, service.addBatch("event"));
		assertEquals(BatchEvent.Status.QUEUE, event.getStatus());
		verify(threadService, org.mockito.Mockito.times(2)).executeInBackground(any());
		verify(threadService).scheduleInBackground(any(UpdateEventJob.class), eq(60L));
	}

	@Test
	public void executesContextServiceUpdateAndReportsStaleData() throws Exception {
		BatchEvent event = event("CTX:userService.save");
		BatchDetail detail = new BatchDetail(event);
		detail.setDataKey("jeff");
		detail.addDataOld("nameNative", "Old");
		detail.addDataNew("nameNative", "New");
		cc.macloud.core.account.entity.User user = new cc.macloud.core.account.entity.User("jeff");
		user.setNameNative("Old");
		DomainService targetService = mock(DomainService.class);
		ApplicationContext context = mock(ApplicationContext.class);
		when(context.getBean("userService")).thenReturn(targetService);
		when(targetService.get("jeff")).thenReturn(user);
		service.setApplicationContext(context);

		service.executeJob(detail);
		assertTrue(detail.getExecuteStatus());
		assertEquals("New", user.getNameNative());
		verify(targetService).save(user);

		BatchDetail stale = new BatchDetail(event);
		stale.setDataKey("jeff");
		stale.addDataOld("nameNative", "Different");
		stale.addDataNew("nameNative", "Ignored");
		service.executeJob(stale);
		assertFalse(stale.getExecuteStatus());
		assertTrue(stale.getFailMessage().contains("原值不符"));
	}

	private static void authenticate(User user) {
		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken(user, "password"));
	}

	private static void setField(Object target, String name, Object value) throws Exception {
		Field field = target.getClass().getSuperclass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}

	private BatchEvent event(String function) {
		return event(function, BatchEvent.Type.UPDATE);
	}

	private BatchEvent event(String function, BatchEvent.Type type) {
		String json = "{\"entity\":\"cc.macloud.core.account.entity.User\",\"type\":\"" + type.name() + "\","
				+ "\"editAttributes\":\"nameNative\",\"executeGet\":\"get\"}";
		BatchEvent event = new BatchEvent(new Option("batch", "batch", null, 1, function, json));
		event.setCreateUser("jeffma");
		return event;
	}
}
