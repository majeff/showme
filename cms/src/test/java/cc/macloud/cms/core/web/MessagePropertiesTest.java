package cc.macloud.cms.core.web;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.Test;

/** 驗證 Web 訊息資源固定使用 UTF-8 且語系 key 一致。 */
public class MessagePropertiesTest {
	private static final Path MESSAGE_DIRECTORY = Path.of("WebContent", "WEB-INF", "msg");
	private static final Pattern UNICODE_ESCAPE = Pattern.compile("\\\\u[0-9a-fA-F]{4}");
	private static final Pattern MESSAGE_PARAMETER = Pattern.compile("\\{\\d+}");
	private static final Pattern MESSAGE_REFERENCE = Pattern.compile("[\"']((?:errors|msg)\\.[A-Za-z0-9_.]+)[\"']");

	@Test
	public void messageFilesUseReadableUtf8WithoutBomOrUnicodeEscapes() throws Exception {
		assertReadableUtf8("message.properties");
		assertReadableUtf8("message_en.properties");
		assertReadableUtf8("error.properties");
		assertReadableUtf8("error_en.properties");
	}

	@Test
	public void localeFilesContainTheSameKeys() throws Exception {
		assertEquals(keys("message.properties"), keys("message_en.properties"));
		assertEquals(keys("error.properties"), keys("error_en.properties"));
	}

	@Test
	public void localeFilesContainTheSameMessageParameters() throws Exception {
		assertEquals(parameters("message.properties"), parameters("message_en.properties"));
		assertEquals(parameters("error.properties"), parameters("error_en.properties"));
	}

	@Test
	public void allSourceReferencesExistInDefaultAndEnglishBundles() throws Exception {
		Set<String> available = new HashSet<>(keys("message.properties"));
		available.addAll(keys("error.properties"));
		Set<String> english = new HashSet<>(keys("message_en.properties"));
		english.addAll(keys("error_en.properties"));
		Set<String> references = new HashSet<>();
		Path root = Path.of("..").normalize();
		collectReferences(root.resolve("core/src/main/java"), references);
		collectReferences(root.resolve("cms/src/main/java"), references);
		collectReferences(Path.of("WebContent", "WEB-INF"), references);
		Set<String> missingDefault = missing(references, available);
		Set<String> missingEnglish = missing(references, english);
		assertTrue("Missing default messages: " + missingDefault, missingDefault.isEmpty());
		assertTrue("Missing English messages: " + missingEnglish, missingEnglish.isEmpty());
	}

	@Test
	public void messageSourceDeclaresUtf8() throws Exception {
		String configuration = Files.readString(Path.of("WebContent", "WEB-INF", "appServlet-servlet.xml"),
				StandardCharsets.UTF_8);
		assertTrue(configuration.contains("<property name=\"defaultEncoding\" value=\"UTF-8\""));
	}

	private void assertReadableUtf8(String fileName) throws Exception {
		Path path = MESSAGE_DIRECTORY.resolve(fileName);
		byte[] bytes = Files.readAllBytes(path);
		assertFalse(fileName + " must not have a UTF-8 BOM", bytes.length >= 3 && bytes[0] == (byte) 0xef
				&& bytes[1] == (byte) 0xbb && bytes[2] == (byte) 0xbf);
		assertTrue(fileName + " must be valid UTF-8", isValidUtf8(bytes));
		String content = StandardCharsets.UTF_8.decode(ByteBuffer.wrap(bytes)).toString();
		assertFalse(fileName + " must not contain Unicode escapes", UNICODE_ESCAPE.matcher(content).find());
	}

	private Set<String> keys(String fileName) throws Exception {
		return entries(fileName).keySet();
	}

	private Map<String, Set<String>> parameters(String fileName) throws Exception {
		Map<String, Set<String>> result = new LinkedHashMap<>();
		for (Map.Entry<String, String> entry : entries(fileName).entrySet()) {
			Set<String> parameters = new LinkedHashSet<>();
			Matcher matcher = MESSAGE_PARAMETER.matcher(entry.getValue());
			while (matcher.find()) {
				parameters.add(matcher.group());
			}
			result.put(entry.getKey(), parameters);
		}
		return result;
	}

	private Map<String, String> entries(String fileName) throws Exception {
		Map<String, String> entries = new LinkedHashMap<>();
		for (String line : Files.readAllLines(MESSAGE_DIRECTORY.resolve(fileName), StandardCharsets.UTF_8)) {
			int separator = line.indexOf('=');
			if (separator > 0) {
				entries.put(line.substring(0, separator).trim(), line.substring(separator + 1));
			}
		}
		return entries;
	}

	private void collectReferences(Path path, Set<String> references) throws Exception {
		try (java.util.stream.Stream<Path> paths = Files.walk(path)) {
			paths.filter(Files::isRegularFile).filter(this::isSourceFile).forEach(file -> {
				try {
					Matcher matcher = MESSAGE_REFERENCE.matcher(Files.readString(file, StandardCharsets.UTF_8));
					while (matcher.find()) {
						references.add(matcher.group(1));
					}
				} catch (Exception e) {
					throw new IllegalStateException("Cannot inspect message references in " + file, e);
				}
			});
		}
	}

	private boolean isSourceFile(Path path) {
		String name = path.getFileName().toString();
		return name.endsWith(".java") || name.endsWith(".jsp") || name.endsWith(".tag") || name.endsWith(".xml");
	}

	private Set<String> missing(Set<String> references, Set<String> available) {
		Set<String> missing = new HashSet<>(references);
		missing.removeAll(available);
		return missing;
	}

	private boolean isValidUtf8(byte[] bytes) {
		try {
			StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
					.onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes));
			return true;
		} catch (CharacterCodingException e) {
			return false;
		}
	}
}
