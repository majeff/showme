package cc.macloud.core.common.utils;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Velocity 樣板使用的數字格式工具，取代 Velocity Tools NumberTool。
 */
public class TemplateNumberTool {

	private static final Locale DEFAULT_LOCALE = Locale.getDefault();

	public String format(Object value) {
		return format("#,##0.###", value);
	}

	public String currency(Object value) {
		return NumberFormat.getCurrencyInstance(DEFAULT_LOCALE).format(toNumber(value));
	}

	public String integer(Object value) {
		return NumberFormat.getIntegerInstance(DEFAULT_LOCALE).format(toNumber(value));
	}

	public String number(Object value) {
		return NumberFormat.getNumberInstance(DEFAULT_LOCALE).format(toNumber(value));
	}

	public String percent(Object value) {
		return NumberFormat.getPercentInstance(DEFAULT_LOCALE).format(toNumber(value));
	}

	public String format(String pattern, Object value) {
		return format(pattern, value, DEFAULT_LOCALE);
	}

	public String format(String pattern, Object value, Locale locale) {
		if (value == null) {
			return null;
		}
		return new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(locale)).format(toNumber(value));
	}

	public NumberFormat getNumberFormat(String pattern, Locale locale) {
		return new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(locale));
	}

	public Number toNumber(Object value) {
		return toNumber(null, value, DEFAULT_LOCALE);
	}

	public Number toNumber(String pattern, Object value) {
		return toNumber(pattern, value, DEFAULT_LOCALE);
	}

	public Number toNumber(String pattern, Object value, Locale locale) {
		if (value == null) {
			return null;
		}
		if (value instanceof Number) {
			return (Number) value;
		}
		try {
			NumberFormat formatter = StringUtils.isNotBlank(pattern) ? getNumberFormat(pattern, locale)
					: NumberFormat.getNumberInstance(locale);
			return formatter.parse(String.valueOf(value));
		} catch (Exception e) {
			return null;
		}
	}
}
