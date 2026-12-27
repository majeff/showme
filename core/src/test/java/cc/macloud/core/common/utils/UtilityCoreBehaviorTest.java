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

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.Serializable;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.HashMap;

import org.apache.commons.beanutils.ConversionException;
import org.junit.Test;

import cc.macloud.core.common.utils.convert.CurrencyConverter;
import cc.macloud.core.common.utils.convert.DateConverter;
import cc.macloud.core.common.utils.convert.TimestampConverter;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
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
	public void convertsHexHashesAndCompressedBytes() throws Exception {
		byte[] source = "showme 測試".getBytes(StandardCharsets.UTF_8);
		String hex = BytesUtils.bytesToHex(source);
		assertArrayEquals(source, BytesUtils.hexToBytes(hex));
		assertEquals("E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855",
				BytesUtils.hashSignature(""));
		assertNull(BytesUtils.hashSignature(null));
		Method hash = BytesUtils.class.getDeclaredMethod("hashSignature", String.class, String.class);
		hash.setAccessible(true);
		java.lang.reflect.InvocationTargetException failure = assertThrows(java.lang.reflect.InvocationTargetException.class,
				() -> hash.invoke(null, "secret", "missing-digest"));
		assertTrue(failure.getCause() instanceof IllegalStateException);

		byte[] compressed = BytesUtils.zipString(source);
		assertArrayEquals(source, BytesUtils.unzipString(compressed));
		byte[] invalid = new byte[] { 1, 2, 3 };
		assertSame(invalid, BytesUtils.unzipString(invalid));
		assertNull(BytesUtils.zipString(null));
		assertNull(BytesUtils.unzipString(null));
	}

	@Test
	public void preservesLegacyPasswordCompatibility() throws Exception {
		Constructor<PasswordUtils> constructor = PasswordUtils.class.getDeclaredConstructor();
		constructor.setAccessible(true);
		constructor.newInstance();
		assertEquals("", PasswordUtils.encodePassword(null, "legacy-key"));
		String custom = PasswordUtils.encodePassword("secret", "legacy-key");
		assertEquals("secret", PasswordUtils.decodePassword(custom, "legacy-key"));
		String defaultKey = PasswordUtils.encodePassword("secret", null);
		assertEquals("secret", PasswordUtils.decodePassword(defaultKey, null));
		assertEquals("", PasswordUtils.decodePassword("bad", "key"));

		PrintStream original = System.out;
		System.setOut(new PrintStream(new ByteArrayOutputStream()));
		try {
			PasswordUtils.main(null);
			PasswordUtils.main(new String[] { "enc" });
			PasswordUtils.main(new String[] { "enc", "secret" });
			PasswordUtils.main(new String[] { "enc", "secret", "legacy-key" });
			PasswordUtils.main(new String[] { "dec", defaultKey });
			PasswordUtils.main(new String[] { "dec", custom, "legacy-key" });
			PasswordUtils.main(new String[] { "unknown", "secret", "key" });
		} finally {
			System.setOut(original);
		}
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
		assertThrows(IllegalArgumentException.class, () -> JsonUtils.readStringArray("{}", "missing"));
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
		Logger logger = (Logger) org.slf4j.LoggerFactory.getLogger(CurrencyConverter.class);
		Level level = logger.getLevel();
		try {
			logger.setLevel(Level.INFO);
			currency.convert(Double.class, "1.00");
			currency.convert(String.class, 1.0d);
		} finally {
			logger.setLevel(level);
		}

		DateConverter dates = new DateConverter();
		assertNull(dates.convert(Date.class, null));
		assertNull(dates.convert(Date.class, ""));
		Date date = DateUtils.convertStringToDate("2026-12-27");
		assertEquals(date, dates.convert(Date.class, "2026-12-27"));
		assertEquals("2026/12/27", dates.convert(String.class, date));
		assertEquals("raw", dates.convert(String.class, "raw"));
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
		assertEquals("raw", timestamps.convert(String.class, "raw"));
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

	@Test
	public void convertsChineseNumberAndBuildsAllCriteriaBranches() throws Exception {
		Constructor<ChineseNumberUtils> constructor = ChineseNumberUtils.class.getDeclaredConstructor();
		constructor.setAccessible(true);
		constructor.newInstance();
		assertThrows(NumberFormatException.class,
				() -> ChineseNumberUtils.toChineseStr(new BigDecimal("-1"), ChineseNumberUtils.ARYBIGNUM, true, true));
		assertThrows(NumberFormatException.class, () -> ChineseNumberUtils.toChineseStr(
				new BigDecimal("10000000000000000"), ChineseNumberUtils.ARYBIGNUM, true, true));
		assertEquals("零", ChineseNumberUtils.toChineseStr(BigDecimal.ZERO, ChineseNumberUtils.ARYBIGNUM, false, true));
		assertEquals("零元整", ChineseNumberUtils.toChineseStr(BigDecimal.ZERO, ChineseNumberUtils.ARYBIGNUM, true, true));
		assertNotNull(ChineseNumberUtils.toChineseStr(new BigDecimal("1000000000000000"),
				ChineseNumberUtils.CHIBIGNUM, true, true));
		assertNotNull(ChineseNumberUtils.toChineseStr(Integer.valueOf(1001), ChineseNumberUtils.ARYBIGNUM, true, false));
		assertNotNull(ChineseNumberUtils.toChineseStr(new BigDecimal("10000000"), ChineseNumberUtils.ARYBIGNUM, false, true));
		assertEquals("一月", ChineseNumberUtils.getChineseMonth(1));

		var split = ChineseNumberUtils.class.getDeclaredMethod("splitNum", String.class, List.class);
		split.setAccessible(true);
		List<String> chunks = new ArrayList<>();
		split.invoke(null, null, chunks);
		split.invoke(null, "", chunks);
		split.invoke(null, "1", chunks);
		split.invoke(null, "123456789", chunks);
		Method change = ChineseNumberUtils.class.getDeclaredMethod("changeIntStr", StringBuffer.class, List.class,
				int.class, boolean.class, String[].class, String[].class);
		change.setAccessible(true);
		String[] nums = { "零", "一", "二", "三", "四", "五", "六", "七", "八", "九" };
		String[] units = { "千", "百", "十" };
		change.invoke(null, new StringBuffer(), Arrays.asList((String) null), 0, true, nums, units);
		change.invoke(null, new StringBuffer(), Arrays.asList(""), 0, true, nums, units);
		change.invoke(null, new StringBuffer(), Arrays.asList("123"), 0, true, nums, units);
		Method subChange = ChineseNumberUtils.class.getDeclaredMethod("subChange", int.class, int.class,
				StringBuffer.class, StringBuffer.class, String.class, int.class, List.class, boolean.class,
				String[].class, String[].class);
		subChange.setAccessible(true);
		subChange.invoke(null, 0, 3, new StringBuffer(), new StringBuffer(), "123", 0,
				Arrays.asList("123"), true, nums, units);

		CommonCriteria criteria = new CommonCriteria();
		criteria.addEq("a", null).addNe("b", null).addNe("c", 1).addGe("d", null).addGe("e", 1)
				.addLe("f", null).addLe("g", 2).addRlike("h", null).addRlike("i", "x")
				.addIn("j", null).addIn("k", Arrays.<Serializable>asList(1, 2));
		List<Object> values = new ArrayList<>();
		String hql = criteria.buildHql("Sample", new String[] { "a", "b desc", "c asc" }, values);
		assertTrue(hql.contains("o.a is null"));
		assertTrue(hql.contains("o.b is not null"));
		assertTrue(hql.contains("order by o.a desc"));
		assertTrue(!hql.contains("o.d"));
		assertTrue(!hql.contains("o.h"));
		assertTrue(!hql.contains("o.j"));
		assertEquals(6, values.size());

		Map<String, Serializable> eq = new HashMap<>();
		Map<String, Serializable> ne = new HashMap<>();
		Map<String, Serializable> ge = new HashMap<>();
		Map<String, Serializable> le = new HashMap<>();
		Map<String, String> rlike = new HashMap<>();
		Map<String, Collection<Serializable>> in = new HashMap<>();
		CommonCriteria copied = new CommonCriteria(eq, ne, ge, le, rlike, in);
		assertTrue(copied.getEq() == eq && copied.getNe() == ne && copied.getGe() == ge);
		assertTrue(copied.getLe() == le && copied.getRlike() == rlike && copied.getIn() == in);
		copied.setEq(eq); copied.setNe(ne); copied.setGe(ge); copied.setLe(le); copied.setRlike(rlike); copied.setIn(in);
		assertEquals("from Sample o", copied.buildHql("Sample", null, new ArrayList<>()));
		assertTrue(new CommonCriteria().addGe("n", 1).buildHql("Sample", null, new ArrayList<>()).contains("where o.n"));
		assertTrue(new CommonCriteria().addLe("n", 1).buildHql("Sample", null, new ArrayList<>()).contains("where o.n"));
		assertTrue(new CommonCriteria().addIn("n", Arrays.<Serializable>asList(1))
				.buildHql("Sample", null, new ArrayList<>()).contains("where o.n"));
		assertTrue(criteria.toString().contains("eq="));
		assertThrows(cc.macloud.core.common.exception.CoreException.class,
				() -> new CommonCriteria().buildHql("Sample", new String[] { "a sideways" }, new ArrayList<>()));

		CriteriaInRlike inRlike = new CriteriaInRlike();
		inRlike.setInRlike(new HashMap<>());
		assertEquals("from Sample o", inRlike.buildHql("Sample", new String[0], new ArrayList<>()));
		inRlike.addInRlike("name", Arrays.<Serializable>asList());
		assertEquals("from Sample o", inRlike.buildHql("Sample", null, new ArrayList<>()));
		inRlike.addEq("id", 1);
		assertTrue(inRlike.buildHql("Sample", null, new ArrayList<>()).contains("where o.id"));
		inRlike.setEq(new HashMap<>());
		inRlike.addInRlike("name", Arrays.<Serializable>asList("a", "b"));
		List<Object> inValues = new ArrayList<>();
		assertTrue(inRlike.buildHql("Sample", null, inValues).contains("( o.name like ?1 or o.name like ?2 )"));
		inRlike.addIn("id", Arrays.<Serializable>asList(1));
		assertTrue(inRlike.buildHql("Sample", null, new ArrayList<>()).contains("and"));
		assertNotNull(inRlike.getInRlike());
		CriteriaInRlike copiedInRlike = new CriteriaInRlike(inRlike);
		assertTrue(copiedInRlike.getIn() == inRlike.getIn());
		new CriteriaInRlike(null);
		assertNotNull(new CriteriaInRlike(inRlike).toString());
	}

	private static void assertSame(Object expected, Object actual) {
		org.junit.Assert.assertSame(expected, actual);
	}
}
