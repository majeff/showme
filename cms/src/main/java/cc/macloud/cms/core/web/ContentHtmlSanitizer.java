/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.core.web.ContentHtmlSanitizer
   Module Description   : 清理 CMS 內容 HTML
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.core.web;

import org.owasp.html.PolicyFactory;
import org.owasp.html.Sanitizers;

public final class ContentHtmlSanitizer {

	private static final PolicyFactory POLICY = Sanitizers.BLOCKS.and(Sanitizers.FORMATTING)
			.and(Sanitizers.LINKS).and(Sanitizers.IMAGES).and(Sanitizers.TABLES);

	private ContentHtmlSanitizer() {
	}

	public static String sanitize(String html) {
		return POLICY.sanitize(html);
	}
}
