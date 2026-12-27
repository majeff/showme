/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.service.ThreadService
   Module Description   : 共用基礎功能：服務介面
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.service;

import cc.macloud.core.common.batch.AbstractRunJob;
import cc.macloud.core.common.exception.CoreException;

/**
 * @author jeffma
 *
 */
public interface ThreadService {

	/**
	 * Execute runnable in background (asynchronously).
	 *
	 * @param runnable
	 * @throws CoreException
	 *             `errors.core.common.thread.duplicate`：相同工作已在執行中
	 */
	public void executeInBackground(AbstractRunJob runnable);

	public void scheduleInBackground(AbstractRunJob runnable, long second);

	public void scheduleFixdInBackground(AbstractRunJob runnable, long second, long initDelay);

	public void scheduleRateInBackground(AbstractRunJob runnable, long period, long initDelay);

	public String showInfo();

	public void setTimeout(int timeout);

}
