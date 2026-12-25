/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.core.web.ContentHtmlSanitizerTest
   Module Description   : CMS 內容 HTML 清理測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.core.web;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ContentHtmlSanitizerTest {

	@Test
	public void removesExecutableMarkupAndPreservesSafeFormatting() {
		String result = ContentHtmlSanitizer.sanitize(
				"<p>safe<script>alert(1)</script><img src=\"https://example.test/a.png\" onerror=\"alert(1)\"></p>");

		assertTrue(result.contains("<p>safe"));
		assertTrue(result.contains("<img"));
		assertFalse(result.contains("<script"));
		assertFalse(result.contains("onerror"));
	}
}
