/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.utils.UtilityCoreBehaviorTest
   Module Description   : 核心工具行為與錯誤分支測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.utils;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Date;
import java.util.Map;

import org.apache.commons.beanutils.ConversionException;
import org.junit.Test;

import cc.macloud.core.common.utils.convert.CurrencyConverter;
import cc.macloud.core.common.utils.convert.DateConverter;
import cc.macloud.core.common.utils.convert.TimestampConverter;
import cc.macloud.core.common.utils.dao.CommonCriteria;
import cc.macloud.core.common.utils.dao.CriteriaInRlike;

/** 驗證高風險、安全敏感與轉換工具的成功及失敗路徑。 */
public class UtilityCoreBehaviorTest {

	@Test
	public void validatesTaiwanIdentityCheckCode() {
		assertTrue(SecurityIDUtils.ckSecurityID("A123456789"));
		assertFalse(SecurityIDUtils.ckSecurityID("A123456788"));
		assertFalse(SecurityIDUtils.ckSecurityID("1123456789"));
		assertFalse(SecurityIDUtils.ckSecurityID("A12345678X"));
		assertFalse(SecurityIDUtils.ckSecurityID("A123"));
	}

	@Test
	public void convertsHexHashesAndCompressedBytes() {
		byte[] source = "showme 測試".getBytes(StandardCharsets.UTF_8);
		String hex = BytesUtils.bytesToHex(source);
		assertArrayEquals(source, BytesUtils.hexToBytes(hex));
		assertEquals("D41D8CD98F00B204E9800998ECF8427E", BytesUtils.md5Signature(""));
		assertNull(BytesUtils.md5Signature(null));

		byte[] compressed = BytesUtils.zipString(source);
		assertArrayEquals(source, BytesUtils.unzipString(compressed));
		byte[] invalid = new byte[] { 1, 2, 3 };
		assertSame(invalid, BytesUtils.unzipString(invalid));
	}

	@Test
	public void preservesLegacyPasswordCompatibility() {
		String custom = PasswordUtils.encodePassword("secret", "legacy-key");
		assertEquals("secret", PasswordUtils.decodePassword(custom, "legacy-key"));
		String defaultKey = PasswordUtils.encodePassword("secret", null);
		assertEquals("secret", PasswordUtils.decodePassword(defaultKey, null));
	}

	@Test
	public void parsesJsonAndRejectsWrongShapes() {
		String json = "{\"name\":\"showme\",\"items\":[\"a\",\"b\"]}";
		assertEquals("showme", JsonUtils.parse(json).get("name").asText());
		Map<String, Object> map = JsonUtils.toMap(json);
		assertEquals("showme", map.get("name"));
		assertArrayEquals(new String[] { "a", "b" }, JsonUtils.readStringArray(json, "items"));
		assertNotNull(JsonUtils.toJSON(map));

		assertThrows(IllegalArgumentException.class, () -> JsonUtils.parse("{"));
		assertThrows(IllegalArgumentException.class, () -> JsonUtils.readStringArray("{\"items\":1}", "items"));
		assertThrows(IllegalArgumentException.class, () -> JsonUtils.toJSON(new Object() {
			public Object getSelf() {
				return this;
			}
		}));
	}

	@Test
	public void convertsCurrencyAndDatesInBothDirections() {
		CurrencyConverter currency = new CurrencyConverter();
		assertNull(currency.convert(Double.class, null));
		assertNull(currency.convert(Double.class, ""));
		assertEquals(Double.valueOf(1234.5d), currency.convert(Double.class, "1,234.50"));
		assertEquals("1,234.50", currency.convert(String.class, 1234.5d));
		assertThrows(ConversionException.class, () -> currency.convert(Double.class, "invalid"));
		assertThrows(ConversionException.class, () -> currency.convert(Double.class, Integer.valueOf(1)));

		DateConverter dates = new DateConverter();
		assertNull(dates.convert(Date.class, null));
		assertNull(dates.convert(Date.class, ""));
		Date date = DateUtils.convertStringToDate("2026-12-27");
		assertEquals(date, dates.convert(Date.class, "2026-12-27"));
		assertEquals("2026/12/27", dates.convert(String.class, date));
		assertNull(dates.convert(Date.class, "invalid-date"));
		assertThrows(ConversionException.class, () -> dates.convert(Date.class, Integer.valueOf(1)));
		assertThrows(ConversionException.class, () -> dates.convert(Integer.class, date));
	}

	@Test
	public void convertsTimestampsAndCopiesExtendedCriteria() throws Exception {
		TimestampConverter timestamps = new TimestampConverter();
		Date date = DateUtils.convertStringToDate(DateUtils.PATTERN_TIMESTAMP, "2026-12-27 12:34:56");
		assertEquals("2026-12-27 12:34:56", timestamps.convert(String.class, date));
		assertEquals(date, timestamps.convert(Date.class, "2026-12-27 12:34:56"));
		assertNull(timestamps.convert(Date.class, ""));
		assertThrows(ConversionException.class, () -> timestamps.convert(Date.class, Integer.valueOf(1)));

		CommonCriteria base = new CommonCriteria().addEq("type", "A").addRlike("name", "show");
		CriteriaInRlike extended = new CriteriaInRlike(base);
		extended.addInRlike("code", Arrays.<Serializable>asList("A", "B"));
		assertEquals("A", extended.getEq().get("type"));
		assertEquals(2, extended.getInRlike().get("code").size());
		assertNotNull(extended.buildHql("Sample", null, new java.util.ArrayList<>()));

		CriteriaInRlike empty = new CriteriaInRlike(null);
		empty.setInRlike(new java.util.HashMap<>());
		assertTrue(empty.getInRlike().isEmpty());
	}

	private static void assertSame(Object expected, Object actual) {
		org.junit.Assert.assertSame(expected, actual);
	}
}
