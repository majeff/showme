package cc.macloud.core.common.utils;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Velocity 樣板使用的日期格式工具，取代 Velocity Tools DateTool。
 */
public class TemplateDateTool {

	private static final Locale DEFAULT_LOCALE = Locale.getDefault();
	private static final TimeZone DEFAULT_TIME_ZONE = TimeZone.getDefault();

	public static long getSystemTime() {
		return System.currentTimeMillis();
	}

	public static Date getSystemDate() {
		return new Date();
	}

	public static Calendar getSystemCalendar() {
		return Calendar.getInstance();
	}

	public Date getDate() {
		return getSystemDate();
	}

	public Calendar getCalendar() {
		return getSystemCalendar();
	}

	public String format(Object date) {
		return format("yyyy-MM-dd HH:mm:ss", date);
	}

	public String format(String pattern, Object date) {
		return format(pattern, date, DEFAULT_LOCALE, DEFAULT_TIME_ZONE);
	}

	public String format(String pattern, Object date, Locale locale) {
		return format(pattern, date, locale, DEFAULT_TIME_ZONE);
	}

	public String format(String pattern, Object date, Locale locale, TimeZone timeZone) {
		Date value = toDate(date, locale, timeZone);
		if (value == null) {
			return null;
		}
		SimpleDateFormat formatter = new SimpleDateFormat(pattern, locale);
		formatter.setTimeZone(timeZone);
		return formatter.format(value);
	}

	public Date toDate(Object date) {
		return toDate(date, DEFAULT_LOCALE, DEFAULT_TIME_ZONE);
	}

	public Date toDate(Object date, Locale locale) {
		return toDate(date, locale, DEFAULT_TIME_ZONE);
	}

	public Date toDate(Object date, Locale locale, TimeZone timeZone) {
		if (date == null) {
			return null;
		}
		if (date instanceof Date) {
			return (Date) date;
		}
		if (date instanceof Calendar) {
			return ((Calendar) date).getTime();
		}
		if (date instanceof Number) {
			return new Date(((Number) date).longValue());
		}
		return toDate(null, date, locale, timeZone);
	}

	public Date toDate(String pattern, Object date) {
		return toDate(pattern, date, DEFAULT_LOCALE, DEFAULT_TIME_ZONE);
	}

	public Date toDate(String pattern, Object date, Locale locale) {
		return toDate(pattern, date, locale, DEFAULT_TIME_ZONE);
	}

	public Date toDate(String pattern, Object date, Locale locale, TimeZone timeZone) {
		if (date == null) {
			return null;
		}
		if (date instanceof Date || date instanceof Calendar || date instanceof Number) {
			return toDate(date, locale, timeZone);
		}
		String value = String.valueOf(date);
		String[] patterns = pattern == null ? new String[] { "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd" } : new String[] { pattern };
		for (String candidate : patterns) {
			SimpleDateFormat formatter = new SimpleDateFormat(candidate, locale);
			formatter.setLenient(false);
			formatter.setTimeZone(timeZone);
			ParsePosition position = new ParsePosition(0);
			Date parsed = formatter.parse(value, position);
			if (parsed != null && position.getIndex() == value.length()) {
				return parsed;
			}
		}
		return null;
	}
}
