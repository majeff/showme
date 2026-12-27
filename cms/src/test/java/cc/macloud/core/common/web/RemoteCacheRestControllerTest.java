/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.web.RemoteCacheRestControllerTest
   Module Description   : 測試服務、資料存取與 Web 行為
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.web;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import cc.macloud.core.cache.service.CacheService;
import jakarta.servlet.http.HttpServletRequest;

/** 驗證遠端快取 controller 的 IP allowlist、錯誤與清除行為。 */
public class RemoteCacheRestControllerTest {
	private RemoteCacheRestController controller;
	private ApplicationContext context;
	private HttpServletRequest request;
	private CacheService<?> cache;

	@Before
	public void setUp() {
		controller = new RemoteCacheRestController();
		context = mock(ApplicationContext.class);
		request = mock(HttpServletRequest.class);
		cache = mock(CacheService.class);
		when(request.getRemoteAddr()).thenReturn("127.0.0.1");
	}

	@Test
	public void deniesCallerOutsideAllowList() {
		controller.setAllowRegExp("10\\.");
		ResponseEntity<Map<String, Object>> response = controller.clean(null, request);

		assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
		assertFalse((Boolean) response.getBody().get("success"));
	}

	@Test
	public void reportsMissingApplicationContext() {
		ResponseEntity<Map<String, Object>> response = controller.clean(null, request);
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
	}

	@Test
	public void cleansNamedAndAllCaches() {
		controller.setApplicationContext(context);
		when(context.getBean("cache", CacheService.class)).thenReturn(cache);
		assertEquals(1, controller.clean("cache", request).getBody().get("cleaned"));
		verify(cache).destroy();

		when(context.getBeanNamesForType(CacheService.class)).thenReturn(new String[] { "one", "two" });
		when(context.getBean("one", CacheService.class)).thenReturn(cache);
		when(context.getBean("two", CacheService.class)).thenReturn(cache);
		ResponseEntity<Map<String, Object>> response = controller.clean(" ", request);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue((Boolean) response.getBody().get("success"));
		assertEquals(2, response.getBody().get("cleaned"));
	}

	@Test
	public void wrapsContextFailure() {
		controller.setApplicationContext(context);
		when(context.getBean("broken", CacheService.class)).thenThrow(new IllegalStateException("broken"));
		ResponseEntity<Map<String, Object>> response = controller.clean("broken", request);
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
	}
}
