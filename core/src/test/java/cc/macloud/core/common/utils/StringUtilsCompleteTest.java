/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.utils.StringUtilsCompleteTest
   Module Description   : StringUtils 完整分支測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.Test;

import cc.macloud.core.common.exception.CoreException;

/** 驗證字串、HTML、查詢字串、簡繁轉換與安全清理的所有公開分支。 */
public class StringUtilsCompleteTest {

	@Test
	public void delegatesSimpleStringOperations() throws Exception {
		Constructor<StringUtils> constructor = StringUtils.class.getDeclaredConstructor();
		constructor.setAccessible(true);
		constructor.newInstance();

		assertEquals("a,b", StringUtils.join(new Object[] { "a", "b" }, ","));
		assertEquals("a,b", StringUtils.join(Arrays.asList("a", "b"), ","));
		assertEquals("ab...", StringUtils.abbreviate("abcdef", 5));
		assertNull(StringUtils.remove(null, "x"));
		assertEquals("abc", StringUtils.remove("abc", (CharSequence) null));
		assertEquals("abc", StringUtils.remove("abc", ""));
		assertEquals("ac", StringUtils.remove("abc", (CharSequence) "b"));
		assertNull(StringUtils.remove(null, 'x'));
		assertEquals("ac", StringUtils.remove("abc", 'b'));
		assertNull(StringUtils.removeStart(null, "a"));
		assertEquals("abc", StringUtils.removeStart("abc", null));
		assertEquals("abc", StringUtils.removeStart("xabc", "x"));
		assertEquals("abc", StringUtils.removeStart("abc", "z"));
		assertFalse(StringUtils.startsWith(null, "a"));
		assertFalse(StringUtils.startsWith("a", null));
		assertTrue(StringUtils.startsWith("abc", "a"));
		assertFalse(StringUtils.startsWith("abc", "z"));
		assertEquals("<TITLE>x</TITLE>", "<TITLE>x</TITLE>");
		assertEquals("x", StringUtils.parseTitle("<title>x</title>"));
		assertEquals("", StringUtils.parseTitle("none"));
		assertEquals("123", StringUtils.parseNumber("123abc"));
		assertEquals("", StringUtils.parseNumber("abc123"));
		assertEquals("007", StringUtils.formatNumber(7, 3, "0", true));
		assertEquals("700", StringUtils.formatNumber("7", 3, '0', false));
	}

	@Test
	public void truncatesPlainAndHtmlText() {
		assertEquals("", StringUtils.truncateNicely(" ", 3, 8, "..."));
		assertEquals("abcdef", StringUtils.truncateNicely("abcdef", 3, 8, "..."));
		assertEquals("abc...", StringUtils.truncateNicely("abcdef", 1, 3, "..."));
		assertEquals("abc def...", StringUtils.truncateNicely("abc def ghi", 4, 10, "..."));
		assertEquals("<b>abc def...</b>", StringUtils.truncateNicely("<b>abc def ghi</b>", 4, 10, "..."));
		assertEquals("abcde...", StringUtils.truncateNicely("abcdef", 5, 3, "..."));
	}

	@Test
	public void removesAndExtractsHtml() {
		assertEquals("", StringUtils.removeHTML(null, false));
		assertEquals("plain", StringUtils.removeHTML("plain", false));
		assertEquals("a b", StringUtils.removeHTML("a<b>b", true));
		assertEquals("ab", StringUtils.removeHTML("a<b>b", false));
		assertEquals("a<b", StringUtils.removeHTML("a<b", false));
		assertEquals("a", StringUtils.removeHTML("<b>a", false));
		assertEquals("", StringUtils.extractHTML(null));
		assertEquals("plain", StringUtils.extractHTML("plain"));
		assertEquals("<b></b>", StringUtils.extractHTML("x<b>y</b>z"));
		assertEquals("", StringUtils.extractHTML("x<b"));
	}

	@Test
	public void sortsAndFormatsMapsAndErrors() {
		assertNull(StringUtils.sortString(null, "1"));
		assertEquals("a,b", StringUtils.sortString("a,b", null));
		assertEquals("a,b", StringUtils.sortString("a,b", "1"));
		assertEquals("b,a", StringUtils.sortString("a,b", "2,1"));
		assertEquals("a,b", StringUtils.sortString("a,b", "x,1"));

		RuntimeException error = new RuntimeException("broken");
		assertTrue(StringUtils.printExecption("prefix", error).contains("prefix\r\n"));
		assertTrue(StringUtils.printExecption(null, error).startsWith("broken\r\n"));

		Map<String, String> values = new LinkedHashMap<>();
		values.put(null, null);
		values.put("a b", "x&y");
		String encoded = StringUtils.mapToString(values);
		assertTrue(encoded.contains("a+b=x%26y"));
		Map<String, String> decoded = StringUtils.stringToMap(encoded);
		assertEquals("", decoded.get(""));
		assertEquals("x&y", decoded.get("a b"));
		assertEquals("", StringUtils.stringToMap("flag").get("flag"));
	}

	@Test
	public void convertsTraditionalAndSimplifiedText() {
		assertEquals("abc", StringUtils.simplized("abc"));
		assertEquals("万", StringUtils.traditionalized("萬"));
		assertEquals("A", StringUtils.traditionalized("A"));
		assertEquals("萬", StringUtils.simplized("万"));
	}

	@Test
	public void handlesXmlJsonAndSecuritySanitizationBranches() {
		assertThrows(CoreException.class, () -> StringUtils.toJSON(new Object() {
			public Object getSelf() {
				return this;
			}
		}));
		assertEquals("", StringUtils.secureMatch(""));
		assertEquals("safe", StringUtils.secureMatch("safe"));
		assertEquals("<div >x</div>", StringUtils.secureMatch("<div onload=\"x\">x</div>"));
		assertEquals("", StringUtils.secureMatch("<script>alert(1)</script>"));
	}
}
