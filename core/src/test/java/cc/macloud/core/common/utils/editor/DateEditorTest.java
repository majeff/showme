package cc.macloud.core.common.utils.editor;

import static org.junit.Assert.assertEquals;

import java.text.SimpleDateFormat;

import org.junit.Test;

/**
 * 驗證舊日期輸入與 HTML5 datetime-local 輸入相容。
 */
public class DateEditorTest {

	@Test
	public void testParseLegacyDateTime() {
		assertDate("2026-12-26 09:30");
	}

	@Test
	public void testParseHtml5DateTimeLocal() {
		assertDate("2026-12-26T09:30");
	}

	private void assertDate(String value) {
		DateEditor editor = new DateEditor();
		editor.setAsText(value);
		assertEquals("2026-12-26 09:30:00", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(editor.getValue()));
	}
}
