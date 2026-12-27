package cc.macloud.core.common.utils;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.lang.reflect.Method;
import java.util.Date;
import java.util.IdentityHashMap;

import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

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
		assertTrue(xml.contains("<active>true</active>"));
		assertTrue(xml.contains("<initial>X</initial>"));
		assertTrue(xml.contains("<kind>ONE</kind>"));
		assertTrue(xml.contains("<nested>"));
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
	public void coversPrivateSimpleValueAndCleanupPaths() throws Exception {
		Method simple = StringUtils.class.getDeclaredMethod("isXmlSimpleValue", Class.class);
		simple.setAccessible(true);
		assertTrue((Boolean) simple.invoke(null, int.class));
		Method append = StringUtils.class.getDeclaredMethod("appendXmlProperties", Document.class, Element.class,
				Object.class, IdentityHashMap.class);
		append.setAccessible(true);
		Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
		Element root = document.createElement("root");
		append.invoke(null, document, root, "simple", new IdentityHashMap<>());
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

		public Boolean getActive() {
			return Boolean.TRUE;
		}

		public Character getInitial() {
			return 'X';
		}

		public Kind getKind() {
			return Kind.ONE;
		}

		public Date getDate() {
			return new Date(0L);
		}

		public Nested getNested() {
			return new Nested();
		}

		public String getNullValue() {
			return null;
		}

		public void setWriteOnly(String ignored) {
		}
	}

	public enum Kind {
		ONE
	}

	public static class Nested {
		public String getValue() {
			return "nested";
		}
	}
}
