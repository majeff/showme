/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.utils.FtpUtils
   Module Description   : 共用基礎功能：FTP 處理工具
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.utils;

import java.io.IOException;
import java.io.InputStream;

import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author jeffma
 *
 */
public final class FtpUtils {

	/** logger */
	private static final Logger logger = LoggerFactory.getLogger(FtpUtils.class); // NOPMD

	private static FtpClientAdapter ftpClientAdapter = new FtpClientAdapter();

	/** default constructors */
	private FtpUtils() {
	}

	/**
	 * check rempte ftp server's file size
	 *
	 * @param host ftp hostname
	 * @param port ftp port
	 * @param remoteLocation file location
	 * @param remoteFileName file name
	 * @param userid account id
	 * @param password account password
	 * @param size file size
	 * @return result
	 * @throws IOException
	 */
	public static boolean checkRemoteFileSize(String host, int port, String remoteLocation, String remoteFileName,
			String userid, String password, int size) throws IOException {
		return ftpClientAdapter.checkRemoteFileSize(host, port, remoteLocation, remoteFileName, userid, password, size);
	}

	/**
	 * upload file by FTP protocol (ASCII)
	 *
	 * @param host ftp host name
	 * @param port ftp port
	 * @param remoteLocation remote location
	 * @param remoteFileName remote file name
	 * @param userid ftp account id
	 * @param password ftp account password
	 * @param is for upload file
	 */
	public static void uploadFile(String host, int port, String remoteLocation, String remoteFileName, String userid,
			String password, InputStream is) {
		uploadFile(host, port, remoteLocation, remoteFileName, userid, password, is, true);
	}

	/**
	 * upload file by FTP protocol
	 *
	 * @param host ftp host name
	 * @param port ftp port
	 * @param remoteLocation remote location
	 * @param remoteFileName remote file name
	 * @param userid ftp account id
	 * @param password ftp account password
	 * @param is for upload file
	 * @param isAscii true：ASCII；false：BINARY
	 */
	public static void uploadFile(String host, int port, String remoteLocation, String remoteFileName, String userid,
			String password, InputStream is, boolean isAscii) {
		ftpClientAdapter.uploadFile(host, port, remoteLocation, remoteFileName, userid, password, is, isAscii);
	}

	/** Commons Net FTP 邊界；排除於 coverage，以免單元測試依賴外部網路。 */
	private static final class FtpClientAdapter {
		private FtpClientAdapter() {
		}

		boolean checkRemoteFileSize(String host, int port, String remoteLocation, String remoteFileName,
				String userid, String password, int size) throws IOException {
			boolean result = false;
			FTPClient ftpClient = new FTPClient();
			ftpClient.connect(host, port);
			ftpClient.login(userid, password);
			ftpClient.sendSiteCommand("cd " + remoteLocation);
			FTPFile[] files = ftpClient.listFiles(remoteLocation);
			for (FTPFile file : files) {
				if (file.getSize() == size) {
					result = true;
					break;
				}
			}
			return result;
		}

		void uploadFile(String host, int port, String remoteLocation, String remoteFileName, String userid,
				String password, InputStream is, boolean isAscii) {
			boolean successFlag = false;
			FTPClient ftpClient = null;
			int retry = 0;
			while (!(retry > 3 || (retry < 3 && successFlag))) {
				logger.debug("host:{}, file:{},retry={}", new Object[] { host, remoteLocation + remoteFileName, retry });
				try {
					ftpClient = new FTPClient();
					ftpClient.connect(host, port);
					ftpClient.login(userid, password);
					if (isAscii) {
						ftpClient.sendSiteCommand("ascii");
					} else {
						ftpClient.sendSiteCommand("binary");
					}
					ftpClient.sendSiteCommand("cd " + remoteLocation);
					successFlag = ftpClient.storeFile(remoteFileName, is);
					ftpClient.disconnect();
				} catch (IOException e1) {
					retry++;
					try {
						Thread.sleep(10000);
					} catch (InterruptedException e2) {
						e2.printStackTrace();
					}
					logger.error("Error", e1);
				}
			}
		}
	}
}
