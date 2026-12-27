/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.cache.remote.RemoteCacheServiceImplTest
   Module Description   : 測試服務、資料存取與 Web 行為
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.cache.remote;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;
import org.springframework.context.ApplicationContext;

import cc.macloud.core.cache.service.CacheService;
import cc.macloud.core.common.exception.CoreException;

/** 驗證遠端快取清除的單一與批次行為。 */
public class RemoteCacheServiceImplTest {
	private RemoteCacheServiceImpl service;
	private ApplicationContext context;
	private CacheService<?> first;
	private CacheService<?> second;

	@Before
	public void setUp() {
		service = new RemoteCacheServiceImpl();
		context = mock(ApplicationContext.class);
		first = mock(CacheService.class);
		second = mock(CacheService.class);
		service.setApplicationContext(context);
	}

	@Test
	public void returnsFalseWithoutContext() throws Exception {
		service.setApplicationContext(null);
		assertFalse(service.clean("cache"));
	}

	@Test
	public void cleansNamedCache() throws Exception {
		when(context.getBean("cache", CacheService.class)).thenReturn(first);

		assertTrue(service.clean("cache"));
		verify(first).destroy();
	}

	@Test
	public void cleansAllCachesForBlankName() throws Exception {
		when(context.getBeanNamesForType(CacheService.class)).thenReturn(new String[] { "first", "second" });
		when(context.getBean("first", CacheService.class)).thenReturn(first);
		when(context.getBean("second", CacheService.class)).thenReturn(second);

		assertTrue(service.clean(" "));
		verify(first).destroy();
		verify(second).destroy();
	}

	@Test
	public void wrapsContextFailure() throws Exception {
		when(context.getBeanNamesForType(CacheService.class)).thenThrow(new IllegalStateException("broken"));

		try {
			service.clean(null);
			fail("expected CoreException");
		} catch (CoreException expected) {
			assertTrue(expected.getCause() instanceof IllegalStateException);
		}
	}
}
