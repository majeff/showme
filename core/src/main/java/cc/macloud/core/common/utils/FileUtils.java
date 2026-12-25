/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.utils.FileUtils
   Module Description   : 共用基礎功能：檔案處理工具

   Date Created      : 2010/1/20
   Original Author   : jeff.ma
   Team              :
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.utils;

import java.io.File;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author jeff.ma
 * 
 */
public class FileUtils extends org.apache.commons.io.FileUtils {
	private static Logger logger = LoggerFactory.getLogger(FileUtils.class);

	public static int getExistingFileSerialNo(File folder, String prefix) {
		Objects.requireNonNull(folder, "folder");
		Objects.requireNonNull(prefix, "prefix");
		int serialNo = 0;
		String[] fileList = folder.list((dir, name) -> name.startsWith(prefix)
				&& name.indexOf('.', prefix.length()) > prefix.length());
		if (fileList == null) {
			return serialNo;
		}

		int psize = prefix.length();
		logger.debug("get file size: {}, prefix:{}", fileList.length, prefix);
		for (String filename : fileList) {
			String serialText = filename.substring(psize, filename.indexOf('.', psize));
			try {
				int serialNoOfFile = Integer.parseInt(serialText);
				logger.debug("match; fileno:{}, file:{}", serialNoOfFile, filename);
				if (serialNoOfFile > serialNo) {
					serialNo = serialNoOfFile;
				}
			} catch (NumberFormatException e) {
				logger.debug("忽略非數字序號檔案: {}", filename);
			}
		}
		return serialNo;
	}
}
