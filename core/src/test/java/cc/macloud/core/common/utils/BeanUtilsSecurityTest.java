package cc.macloud.core.common.utils;

import static org.junit.Assert.fail;

import org.apache.commons.beanutils.NestedNullException;
import org.apache.commons.beanutils.PropertyUtilsBean;
import org.junit.Test;

/**
 * 驗證 CVE-2025-48734 的 enum classloader 存取已被阻擋。
 */
public class BeanUtilsSecurityTest {

	private enum Sample {
		VALUE
	}

	@Test
	public void testRejectsEnumDeclaredClassProperty() throws Exception {
		try {
			new PropertyUtilsBean().getProperty(Sample.VALUE, "declaredClass");
			fail("不得允許 enum declaredClass 屬性存取");
		} catch (NoSuchMethodException | NestedNullException expected) {
			// 1.11.0 預設封鎖 enum class property。
		}
	}
}
