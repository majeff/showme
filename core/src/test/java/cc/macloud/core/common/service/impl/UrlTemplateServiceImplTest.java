package cc.macloud.core.common.service.impl;

import static org.junit.Assert.assertEquals;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.sun.net.httpserver.HttpServer;

/**
 * 驗證 URL 樣板搬遷至 JDK HttpClient 後的 HTTP 行為。
 */
public class UrlTemplateServiceImplTest {

	private HttpServer server;
	private String query;

	@Before
	public void startServer() throws Exception {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/template", exchange -> {
			query = exchange.getRequestURI().getRawQuery();
			byte[] body = "測試 A&B".getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "text/html; charset=UTF-8");
			exchange.sendResponseHeaders(200, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
		server.start();
	}

	@After
	public void stopServer() {
		server.stop(0);
	}

	@Test
	public void testFormatUsesUtf8AndUrlEncodesQuery() throws Exception {
		UrlTemplateServiceImpl service = new UrlTemplateServiceImpl();
		service.setTimeout(2000);
		Map<String, Object> values = new HashMap<>();
		values.put("name", "王小明 A&B");

		String result = service.format("http://127.0.0.1:" + server.getAddress().getPort() + "/template", values);

		assertEquals("測試 A&B", result);
		assertEquals("name=%E7%8E%8B%E5%B0%8F%E6%98%8E+A%26B", query);
	}
}
