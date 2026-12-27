package cc.macloud.core.common.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;

import javax.imageio.ImageIO;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** 測試 utility 邊界、adapter 與受控檔案資源，不連外部網路。 */
public class UtilsBoundaryCompleteTest {

	@Rule
	public TemporaryFolder temporaryFolder = new TemporaryFolder();

	@Test
	public void coversFileAndPrivateConstructorContracts() throws Exception {
		File folder = temporaryFolder.newFolder("files");
		File value = new File(folder, "sample1.txt");
		FileUtils.writeStringToFile(value, "hello", StandardCharsets.UTF_8);
		assertEquals("hello", FileUtils.readFileToString(value, StandardCharsets.UTF_8));
		Files.writeString(new File(folder, "sample12.txt").toPath(), "12");
		Files.writeString(new File(folder, "samplex.txt").toPath(), "x");
		Files.writeString(new File(folder, "other1.txt").toPath(), "x");
		Files.writeString(new File(folder, "sampleplain").toPath(), "x");
		assertEquals(12, FileUtils.getExistingFileSerialNo(folder, "sample"));
		assertEquals(0, FileUtils.getExistingFileSerialNo(new File(folder, "missing"), "sample"));
		assertThrows(NullPointerException.class, () -> FileUtils.getExistingFileSerialNo(null, "sample"));
		assertThrows(NullPointerException.class, () -> FileUtils.getExistingFileSerialNo(folder, null));
	}

	@Test
	public void coversImageBackgroundResizeFailureAndPalette() throws Exception {
		for (Class<?> type : new Class<?>[] { FileUtils.class, BytesUtils.class, ImageUtils.class }) {
			Constructor<?> constructor = type.getDeclaredConstructor();
			constructor.setAccessible(true);
			constructor.newInstance();
		}

		File background = temporaryFolder.newFile("background.png");
		ImageIO.write(new BufferedImage(30, 30, BufferedImage.TYPE_INT_RGB), "png", background);
		ImageUtils.BACKGROUNDIMG = background;
		BufferedImage resized = ImageUtils.create(40, 25, "AB");
		assertEquals(40, resized.getWidth());
		assertEquals(25, resized.getHeight());
		assertNotNull(ImageUtils.create(30, 30, "AB"));
		assertNotNull(ImageUtils.create(30, 25, "AB"));
		ImageUtils.BACKGROUNDIMG = new File(background.getParentFile(), "missing.png");
		assertNotNull(ImageUtils.create(30, 30, "AB"));
		ImageUtils.BACKGROUNDIMG = null;
		setField(ImageUtils.class, "deepColor", true);
		setField(ImageUtils.class, "randLine", 1);
		assertNotNull(ImageUtils.create(40, 30, "AB"));
		setField(ImageUtils.class, "deepColor", false);
		setField(ImageUtils.class, "randLine", 0);
		assertNotNull(ImageUtils.create(40, 30, "AB"));
	}

	@Test
	@SuppressWarnings("unchecked")
	public void coversLegacyPasswordDefensiveBranches() throws Exception {
		assertTrue(!SecurityIDUtils.ckSecurityID(null));
		Constructor<SecurityIDUtils> constructor = SecurityIDUtils.class.getDeclaredConstructor();
		constructor.setAccessible(true);
		constructor.newInstance();
		assertTrue(SecurityIDUtils.ckSecurityID("A123456789"));
		assertTrue(SecurityIDUtils.ckSecurityID("a123456789"));
		assertTrue(!SecurityIDUtils.ckSecurityID("A123456788"));
		assertTrue(!SecurityIDUtils.ckSecurityID("invalid"));
	}

	private static void setField(Class<?> owner, String name, Object value) throws Exception {
		Field field = owner.getDeclaredField(name);
		field.setAccessible(true);
		field.set(null, value);
	}
}
