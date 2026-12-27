/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.utils.DateUtilsCompleteTest
   Module Description   : DateUtils 完整分支測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Constructor;
import java.util.Calendar;
import java.util.Date;

import org.junit.Test;

import cc.macloud.core.common.utils.editor.DateEditor;

/** 驗證日期格式、區間邊界與各 Calendar field 的完整契約。 */
public class DateUtilsCompleteTest {

	@Test
	public void convertsDatesAndHandlesNullOrInvalidInputs() throws Exception {
		Constructor<DateUtils> constructor = DateUtils.class.getDeclaredConstructor();
		constructor.setAccessible(true);
		constructor.newInstance();

		Date date = DateUtils.convertStringToDate("2026/12/27");
		assertEquals("2026/12/27", DateUtils.convertDateToString(date));
		assertEquals("2026/12/27", DateUtils.convertDateToString("yyyy/MM/dd", date));
		assertEquals("", DateUtils.convertDateToString(null));
		assertNotNull(DateUtils.convertStringToDate("2026-12-27"));
		assertNotNull(DateUtils.convertStringToDate(DateUtils.PATTERN_DATE2, "20261227"));
		assertNull(DateUtils.convertStringToDate("invalid"));
		assertEquals("", DateUtils.getDateTime("yyyy", null));
	}

	@Test
	public void computesTodayTargetAndMinutes() {
		assertNotNull(DateUtils.getToday());
		long delta = DateUtils.getTodayAddDays(1).getTimeInMillis() - DateUtils.getToday().getTimeInMillis();
		assertTrue(delta >= 23 * 60 * 60 * 1000L && delta <= 25 * 60 * 60 * 1000L);
		Calendar target = DateUtils.getTargetDateAddDays(2, DateUtils.convertStringToDate("2026-01-01"));
		assertEquals(Calendar.JANUARY, target.get(Calendar.MONTH));
		assertEquals(3, target.get(Calendar.DAY_OF_MONTH));
		assertNotNull(DateUtils.incrementMinutes(5));
	}

	@Test
	public void calculatesFirstAndLastTimestampsForEveryField() {
		Date date = DateUtils.convertStringToDate("2026-06-15");
		int[] fields = { Calendar.YEAR, Calendar.MONTH, Calendar.DAY_OF_MONTH, Calendar.HOUR_OF_DAY,
				Calendar.MINUTE, Integer.MAX_VALUE };
		for (int field : fields) {
			assertNotNull(DateUtils.getFirstTimestamp(field, date));
			assertNotNull(DateUtils.getLastTimestamp(field, date));
			assertNotNull(DateUtils.getFirstTimestamp(field, null));
			assertNotNull(DateUtils.getLastTimestamp(field, null));
		}
	}

	@Test
	public void checksAllDateBoundaries() {
		Date start = new Date(1000L);
		Date target = new Date(1500L);
		Date end = new Date(2000L);
		assertTrue(DateUtils.checkDateBetween(target, start, end, true, true));
		assertFalse(DateUtils.checkDateBetween(new Date(500L), start, end, true, true));
		assertFalse(DateUtils.checkDateBetween(start, start, end, false, true));
		assertFalse(DateUtils.checkDateBetween(new Date(2500L), start, end, true, true));
		assertFalse(DateUtils.checkDateBetween(end, start, end, true, false));
		assertTrue(DateUtils.checkDateBetween(target, null, null, false, false));
		assertTrue(DateUtils.checkDateBetween(null, null, null, false, false));
	}

	@Test
	public void parsesAndFormatsEveryEditorDateShape() {
		DateEditor editor = new DateEditor();
		editor.setAsText(null);
		assertEquals("", editor.getAsText());
		editor.setAsText("");
		editor.setAsText("2026-12-27");
		assertTrue(editor.getAsText().endsWith("00:00:00"));
		editor.setAsText("2026-12-27 12:34");
		assertTrue(editor.getAsText().endsWith("12:34:00"));
		editor.setAsText("2026-12-27T12:34");
		assertTrue(editor.getAsText().endsWith("12:34:00"));
		editor.setAsText("2026-12-27 12:34:56");
		assertEquals("2026-12-27 12:34:56", editor.getAsText());
		assertThrows(IllegalArgumentException.class, () -> editor.setAsText("bad"));
		assertThrows(IllegalArgumentException.class, () -> editor.setAsText("2026-xx-xx"));
	}

}
