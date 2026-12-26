package cc.macloud.core.cache.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

import org.junit.Before;
import org.junit.Test;

import cc.macloud.core.cache.exception.CacheException;

/**
 * 驗證具名快取搬遷後保留原 singleton 與清除行為。
 */
public class EhCacheServiceImplTest {

	private static final String CACHE_NAME = EhCacheServiceImplTest.class.getName();

	@Before
	public void clearCache() {
		new EhCacheServiceImpl(CACHE_NAME).destroy();
	}

	@Test
	public void testPutGetUpdateAndRemove() throws Exception {
		EhCacheServiceImpl cache = new EhCacheServiceImpl(CACHE_NAME);
		Object original = new Object();
		cache.put("key", original);

		assertSame(original, cache.get("key"));
		cache.update("key", "updated");
		assertEquals("updated", cache.get("key"));
		cache.remove("key");

		try {
			cache.get("key");
			fail("移除後應拋出 CacheException");
		} catch (CacheException expected) {
			// 預期快取 miss。
		}
	}

	@Test
	public void testSameNameSharesCacheAndDestroyClearsIt() throws Exception {
		EhCacheServiceImpl first = new EhCacheServiceImpl(CACHE_NAME);
		EhCacheServiceImpl second = new EhCacheServiceImpl(CACHE_NAME);
		first.put("shared", "value");

		assertEquals("value", second.get("shared"));
		assertSame(first.getCache(), second.getCache());

		second.destroy();
		try {
			first.get("shared");
			fail("destroy 後應為快取 miss");
		} catch (CacheException expected) {
			// 預期快取 miss。
		}
	}
}
