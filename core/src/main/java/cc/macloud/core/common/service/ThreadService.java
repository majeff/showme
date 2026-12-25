/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.service.ThreadService
   Module Description   : 共用基礎功能：服務介面

   Date Created      : 2008/6/2
   Original Author   : jeffma
   Team              :
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.service;

import cc.macloud.core.common.batch.AbstractRunJob;

/**
 * @author jeffma
 * 
 */
public interface ThreadService {

	/**
	 * Execute runnable in background (asynchronously).
	 * 
	 * @param runnable
	 * @throws java.lang.InterruptedException
	 */
	public void executeInBackground(AbstractRunJob runnable);

	public void scheduleInBackground(AbstractRunJob runnable, long second);

	public void scheduleFixdInBackground(AbstractRunJob runnable, long second, long initDelay);

	public void scheduleRateInBackground(AbstractRunJob runnable, long period, long initDelay);

	public String showInfo();

	public void setTimeout(int timeout);

}
