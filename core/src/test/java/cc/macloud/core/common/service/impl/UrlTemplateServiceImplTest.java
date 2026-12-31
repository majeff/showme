package cc.macloud.core.common.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.sun.net.httpserver.HttpServer;

import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.message.entity.Mail;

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
			byte[] body = "<title>通知</title>測試 A&B".getBytes(StandardCharsets.UTF_8);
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

		assertEquals("<title>通知</title>測試 A&B", result);
		assertEquals("name=%E7%8E%8B%E5%B0%8F%E6%98%8E+A%26B", query);
	}

	@Test
	public void combinesMappedUrlWithExistingAndEncodedQueryParameters() throws Exception {
		UrlTemplateServiceImpl service = new UrlTemplateServiceImpl();
		service.setTemplateMapping(Map.of("notice", endpoint("?existing=1")));
		Map<String, Object> values = new HashMap<>();
		values.put("space key", "a/b + c");
		values.put("nullable", null);

		service.format("notice", values);

		assertTrue(query.startsWith("existing=1&"));
		assertTrue(query.contains("space+key=a%2Fb+%2B+c"));
		assertTrue(query.contains("nullable=null"));
	}

	@Test
	public void supportsNullParametersAndBuildsHtmlMailWithUtf8MimeType() throws Exception {
		UrlTemplateServiceImpl service = new UrlTemplateServiceImpl();
		service.setEncoding(null);
		service.setTimeout(0);

		Mail mail = service.formatToMail(endpoint(""), null);

		assertEquals("通知", mail.getSubject());
		assertEquals("<title>通知</title>測試 A&B", mail.getBody());
		assertEquals(Mail.MIME_TYPE_HTML_UTF8, mail.getMimeType());
	}

	@Test
	public void rejectsInvalidUrlAndUnsupportedStringFormatting() {
		UrlTemplateServiceImpl service = new UrlTemplateServiceImpl();
		CoreException invalid = assertThrows(CoreException.class,
				() -> service.format("not a valid url", Collections.emptyMap()));
		assertEquals("errors.core.common.template.invalidUrl", invalid.getMessage());
		assertEquals("errors.core.common.template.unsupported",
				assertThrows(CoreException.class, () -> service.formatByString("body", null, null)).getMessage());
		assertEquals("errors.core.common.template.unsupported",
				assertThrows(CoreException.class, () -> service.formatByStringTemplate("body", null)).getMessage());
	}

	private String endpoint(String suffix) {
		return "http://127.0.0.1:" + server.getAddress().getPort() + "/template" + suffix;
	}
}
