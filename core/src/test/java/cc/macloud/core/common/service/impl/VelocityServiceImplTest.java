package cc.macloud.core.common.service.impl;

import static org.junit.Assert.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

import cc.macloud.core.common.utils.TemplateDateTool;
import cc.macloud.core.common.utils.TemplateNumberTool;

/**
 * 驗證 Velocity Engine 與本地樣板工具相容。
 */
public class VelocityServiceImplTest {

	@Test
	public void testTemplateToolsFormatValues() throws Exception {
		VelocityServiceImpl service = new VelocityServiceImpl();
		Map<String, Object> values = new HashMap<>();
		values.put("value", 3);
		values.put("date", new java.text.SimpleDateFormat("yyyy-MM-dd").parse("2026-01-02"));

		assertEquals("003 / 2026-01-02", service.formatByString(
				"$numberTool.format('000', $value) / $dateTool.format('yyyy-MM-dd', $date)",
				new String[] { "value", "date" }, new Object[] { values.get("value"), values.get("date") }));
	}

	@Test
	public void testNumberAndDateToolConversion() throws Exception {
		TemplateNumberTool numberTool = new TemplateNumberTool();
		TemplateDateTool dateTool = new TemplateDateTool();

		assertEquals(12, numberTool.toNumber("12").intValue());
		assertEquals("2026-01-02", dateTool.format("yyyy-MM-dd", dateTool.toDate("2026-01-02")));
	}
}
