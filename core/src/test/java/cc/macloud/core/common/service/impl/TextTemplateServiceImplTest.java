package cc.macloud.core.common.service.impl;

import static org.junit.Assert.assertEquals;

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
	public void testFormatFromClasspathFile() throws Exception {
		Map<String, Object> values = new HashMap<>();
		values.put("name", "測試");

		assertEquals("使用者：測試", service.format("test/User", values));
	}

	@Test(expected = CoreException.class)
	public void testRejectsPathTraversal() throws Exception {
		service.format("../secret", Map.of());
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
