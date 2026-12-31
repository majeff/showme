package cc.macloud.core.common.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

import cc.macloud.core.common.exception.CoreException;

/**
 * 驗證有限字串樣板可讀取 map、JavaBean 與 classpath 檔案。
 */
public class TextTemplateServiceImplTest {

	private final TextTemplateServiceImpl service = new TextTemplateServiceImpl();

	@Test
	public void testFormatByStringTemplate() throws Exception {
		Map<String, Object> values = new HashMap<>();
		values.put("user", new Sample("tester"));
		values.put("empty", null);

		assertEquals("tester /  / ", service.formatByStringTemplate(
				"${user.name} / ${empty} / ${user.missing}", values));
		assertEquals("", service.formatByStringTemplate("${user.class}", values));
		assertEquals("&lt;b&gt;&amp;&quot;&#39;", service.formatByStringTemplate("${html:name}",
				Map.of("name", "<b>&\"'")));
	}

	@Test
	public void wrapsPropertyResolutionFailuresAndHandlesClassAccess() {
		assertThrows(CoreException.class, () -> service.formatByStringTemplate("${broken.name}",
				Map.of("broken", new BrokenProperty())));
		assertEquals("", service.formatByStringTemplate("${broken.class.name}", Map.of("broken", new BrokenProperty())));
	}

	@Test
	public void testFormatFromClasspathFile() throws Exception {
		Map<String, Object> values = new HashMap<>();
		values.put("name", "測試");

		assertEquals("使用者：測試", service.format("test/User", values));
	}

	@Test
	public void formatsArraysNullsMailAndConfiguredPrefix() throws Exception {
		assertEquals("", service.formatByStringTemplate(null, null));
		assertEquals("a=1", service.formatByString("a=${a}", new String[] { "a" }, new Object[] { 1 }));
		assertEquals("a=", service.formatByString("a=${missing}", null, null));
		assertEquals("Taipei", service.formatByStringTemplate("${profile.address.city}",
				Map.of("profile", Map.of("address", Map.of("city", "Taipei")))));

		service.setPathPrefix("template/");
		cc.macloud.core.message.entity.Mail mail = service.formatToMail("test/User", Map.of("name", "測試"));
		assertEquals("使用者：測試", mail.getBody());
		assertEquals("text/html; charset=UTF-8", mail.getMimeType());
	}

	@Test
	public void rejectsInvalidArrayAndTemplateInputs() throws Exception {
		assertThrows(CoreException.class,
				() -> service.formatByString("${a}", new String[] { "a" }, new Object[0]));
		assertThrows(CoreException.class, () -> service.formatByString("${a}", null, new Object[0]));
		assertThrows(CoreException.class, () -> service.formatByString("${a}", new String[0], null));
		assertThrows(CoreException.class, () -> service.format("", Map.of()));
		assertThrows(CoreException.class, () -> service.format("bad name", Map.of()));
		assertThrows(CoreException.class, () -> service.format("/absolute", Map.of()));
	}

	@Test(expected = CoreException.class)
	public void rejectsMissingTemplate() throws Exception {
		service.format("missing", Map.of());
	}

	@Test(expected = CoreException.class)
	public void testRejectsPathTraversal() throws Exception {
		service.format("../secret", Map.of());
	}

	public static class BrokenProperty {
		public String getName() {
			throw new IllegalStateException("broken property");
		}
	}

	public static class Sample {
		private final String name;

		public Sample(String name) {
			this.name = name;
		}

		public String getName() {
			return name;
		}
	}
}
