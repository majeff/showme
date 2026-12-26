package cc.macloud.core.common.utils;

import static org.junit.Assert.assertEquals;

import java.io.File;
import java.nio.file.Files;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * 檔案工具的最小相依驗證。
 */
public class FileUtilsTest {

	@Rule
	public TemporaryFolder temporaryFolder = new TemporaryFolder();

	@Test
	public void testGetExistingFileSerialNoWithoutOro() throws Exception {
		File folder = temporaryFolder.newFolder("files");
		Files.writeString(new File(folder, "report2.txt").toPath(), "x");
		Files.writeString(new File(folder, "report15.csv").toPath(), "x");
		Files.writeString(new File(folder, "reportdraft.txt").toPath(), "x");
		Files.writeString(new File(folder, "other99.txt").toPath(), "x");

		assertEquals(15, FileUtils.getExistingFileSerialNo(folder, "report"));
		assertEquals(0, FileUtils.getExistingFileSerialNo(new File(folder, "missing"), "report"));
	}
}
