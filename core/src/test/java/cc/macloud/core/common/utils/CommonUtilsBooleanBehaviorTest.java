/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.utils.CommonUtilsBooleanBehaviorTest
   Module Description   : 共用工具 boolean 參數行為測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.awt.image.BufferedImage;
import java.util.Date;

import org.junit.Test;

/** 驗證共用工具 boolean 參數的 true/false 行為不變。 */
public class CommonUtilsBooleanBehaviorTest {

	@Test
	public void formatsChineseNumberCoinAndZeroOptions() {
		String withCoin = ChineseNumberUtils.toChineseStr(100, ChineseNumberUtils.ARYBIGNUM, true, true);
		String withoutCoin = ChineseNumberUtils.toChineseStr(100, ChineseNumberUtils.ARYBIGNUM, false, true);
		assertFalse(withCoin.equals(withoutCoin));
		assertTrue(withCoin.contains("元"));

		String withZero = ChineseNumberUtils.toChineseStr(1001, ChineseNumberUtils.ARYBIGNUM, false, true);
		String withoutZero = ChineseNumberUtils.toChineseStr(1001, ChineseNumberUtils.ARYBIGNUM, false, false);
		assertFalse(withZero.equals(withoutZero));
		assertTrue(withZero.contains("零"));
		assertFalse(withoutZero.contains("零"));
	}

	@Test
	public void checksDateBoundariesInclusivelyOrExclusively() {
		Date start = new Date(1000L);
		Date end = new Date(2000L);

		assertTrue(DateUtils.checkDateBetween(start, start, end, true, true));
		assertFalse(DateUtils.checkDateBetween(start, start, end, false, true));
		assertTrue(DateUtils.checkDateBetween(end, start, end, true, true));
		assertFalse(DateUtils.checkDateBetween(end, start, end, true, false));
	}

	@Test
	public void formatsPrefixesAndHtmlSpacing() {
		assertEquals("0007", StringUtils.formatNumber(7, 4, '0', true));
		assertEquals("7000", StringUtils.formatNumber(7, 4, '0', false));
		assertEquals("a b", StringUtils.removeHTML("a<b>b", true));
		assertEquals("ab", StringUtils.removeHTML("a<b>b", false));
	}

	@Test
	public void createsAndResizesImages() {
		BufferedImage image = ImageUtils.create(120, 40, "AB");
		assertEquals(120, image.getWidth());
		assertEquals(40, image.getHeight());

		BufferedImage resized = ImageUtils.resize(image, 60, 20);
		assertNotNull(resized);
		assertEquals(60, resized.getWidth());
		assertEquals(20, resized.getHeight());
	}
}
