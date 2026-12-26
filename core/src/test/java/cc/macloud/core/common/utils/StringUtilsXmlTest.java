package cc.macloud.core.common.utils;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import cc.macloud.core.common.exception.CoreException;

/**
 * 驗證 XML 輸出搬遷不依賴 Commons Betwixt。
 */
public class StringUtilsXmlTest {

	@Test
	public void testToXmlEscapesTextAndKeepsProperties() throws Exception {
		String xml = StringUtils.toXML(new Sample(), false);

		assertTrue(xml.startsWith("<StringUtilsXmlTestSample id=\"1\">"));
		assertTrue(xml.contains("<count>2</count>"));
		assertTrue(xml.contains("<name>A&lt;&amp;</name>"));
		assertFalse(xml.contains("<?xml"));
	}

	@Test
	public void testToXmlPrettyPrintAddsLineBreaks() throws Exception {
		String xml = StringUtils.toXML(new Sample(), true);

		assertTrue(xml.contains(System.lineSeparator()));
		assertTrue(xml.contains("<name>A&lt;&amp;</name>"));
	}

	@Test
	public void testToXmlRejectsCircularReferences() throws Exception {
		Recursive recursive = new Recursive();
		recursive.self = recursive;

		try {
			StringUtils.toXML(recursive, false);
			fail("循環參照應拋出 CoreException");
		} catch (CoreException expected) {
			assertTrue(expected.getCause() instanceof IllegalArgumentException);
		}
	}

	public static class Recursive {
		private Recursive self;

		public Recursive getSelf() {
			return self;
		}
	}

	public static class Sample {
		public String getName() {
			return "A<&";
		}

		public int getCount() {
			return 2;
		}
	}
}
