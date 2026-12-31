/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.service.impl.DomainServiceImplTest
   Module Description   : 測試服務、資料存取與 Web 行為
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;

import org.junit.Before;
import org.junit.Test;

import cc.macloud.core.cache.exception.CacheException;
import cc.macloud.core.cache.service.CacheService;
import cc.macloud.core.common.dao.ObjectDao;
import cc.macloud.core.common.utils.dao.CommonCriteria;

/** 驗證 DomainService 的快取降級與 DAO 委派規則。 */
public class DomainServiceImplTest {
	private DomainServiceImpl<TestEntity> service;
	private ObjectDao<TestEntity> dao;
	private CacheService<TestEntity> cache;

	@Before
	@SuppressWarnings("unchecked")
	public void setUp() {
		service = new DomainServiceImpl<>();
		dao = mock(ObjectDao.class);
		cache = mock(CacheService.class);
		service.setDao(dao);
	}

	@Test
	public void usesDaoWhenCacheIsMissing() throws Exception {
		TestEntity entity = new TestEntity("one");
		when(dao.get("one")).thenReturn(entity);

		assertSame(entity, service.get("one"));
		verify(dao).get("one");
	}

	@Test
	public void fallsBackToDaoAndWarmsCache() throws Exception {
		TestEntity entity = new TestEntity("one");
		service.setCache(cache);
		service.setCacheAttribute("key");
		when(cache.get("one")).thenThrow(new CacheException("miss"));
		when(dao.get("one")).thenReturn(entity);

		assertSame(entity, service.get("one"));
		verify(cache).put("one", entity);
	}

	@Test
	public void returnsCacheHitWithoutDao() throws Exception {
		TestEntity entity = new TestEntity("one");
		service.setCache(cache);
		when(cache.get("one")).thenReturn(entity);

		assertSame(entity, service.get("one"));
	}

	@Test
	public void ignoresCacheInvalidationFailure() throws Exception {
		TestEntity entity = new TestEntity("one");
		service.setCache(cache);
		service.setCacheAttribute("missingProperty");
		doThrow(new RuntimeException("invalid")).when(cache).remove(any());
		when(dao.saveOrUpdate(entity)).thenReturn(entity);

		assertSame(entity, service.save(entity));
		verify(dao).saveOrUpdate(entity);
	}

	@Test
	public void propagatesDaoFailuresAndPreservesNullResults() throws Exception {
		TestEntity entity = new TestEntity("one");
		RuntimeException failure = new RuntimeException("dao failure");
		when(dao.saveOrUpdate(entity)).thenThrow(failure);
		assertSame(failure, assertThrows(RuntimeException.class, () -> service.save(entity)));
		org.mockito.Mockito.reset(dao);
		when(dao.saveOrUpdate(entity)).thenReturn(null);
		assertNull(service.save(entity));
		when(dao.getListPageable(any(), any(), eq(0), eq(1))).thenReturn(null);
		assertNull(service.getSingle(new CommonCriteria(), null));
	}

	@Test
	public void delegatesPagingWithDefaultOrProvidedSort() throws Exception {
		CommonCriteria criteria = new CommonCriteria();
		String[] customSort = { "key asc" };
		when(dao.getListPageable(any(CommonCriteria.class), any(String[].class), eq(2), eq(5)))
				.thenReturn(Collections.singletonList(new TestEntity("one")));

		assertEquals(1, service.getAll(2, 5, null).size());
		assertEquals(1, service.getList(2, 5, criteria, customSort).size());
		verify(dao).getListPageable(criteria, customSort, 2, 5);
	}

	@Test
	public void getsSingleOrNull() throws Exception {
		CommonCriteria criteria = new CommonCriteria();
		when(dao.getListPageable(criteria, null, 0, 1)).thenReturn(Collections.emptyList());
		assertNull(service.getSingle(criteria, null));

		TestEntity entity = new TestEntity("one");
		when(dao.getListPageable(criteria, null, 0, 1)).thenReturn(Collections.singletonList(entity));
		assertSame(entity, service.getSingle(criteria, null));
	}

	@Test
	public void deletesEntityAndDelegatesCounters() throws Exception {
		TestEntity entity = new TestEntity("one");
		service.setCache(cache);
		service.setCacheAttribute("key");
		when(dao.getListSize(null)).thenReturn(3L);

		service.delete(entity);
		assertEquals(3L, service.getAllSize());
		verify(cache).remove("one");
		verify(dao).delete(entity);
	}

	/** 測試用實體，僅提供快取屬性。 */
	public static class TestEntity {
		private String key;

		public TestEntity(String key) {
			this.key = key;
		}

		public String getKey() {
			return key;
		}
	}
}
