/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.utils.convert.TimestampConverter
   Module Description   : 共用基礎功能：型別轉換工具
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.utils.convert;

import java.util.Date;

import org.apache.commons.beanutils.ConversionException;

import cc.macloud.core.common.utils.DateUtils;
import cc.macloud.core.common.utils.StringUtils;

/**
 * This class is converts a java.util.Date to a String and a String to a java.util.Date for use as a Timestamp. It is
 * used by BeanUtils when copying properties.
 *
 * <p>
 * <a href="TimestampConverter.java.html"><i>View Source</i></a>
 * </p>
 *
 * @author <a href="mailto:dan@getrolling.com">Dan Kibler</a>
 */
@SuppressWarnings("rawtypes")
public class TimestampConverter extends DateConverter {
	@Override
	protected Object convertToDate(Class type, Object value) {

		if (value instanceof String) {
			if (StringUtils.isEmpty(value.toString())) {
				return null;
			}
			return DateUtils.convertStringToDate(DateUtils.PATTERN_TIMESTAMP, (String) value);
		}

		throw new ConversionException("Could not convert " + value.getClass().getName() + " to " + type.getName());
	}

	@Override
	protected Object convertToString(Class type, Object value) {
		if (value instanceof Date) {
			return DateUtils.convertDateToString(DateUtils.PATTERN_TIMESTAMP, (Date) value);
		}

		return value.toString();
	}
}
