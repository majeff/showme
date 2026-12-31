/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.service.impl.ThreadServiceImplTest
   Module Description   : 背景執行緒服務單元測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.concurrent.ScheduledThreadPoolExecutor;

import org.junit.After;
import org.junit.Test;

import cc.macloud.core.common.batch.AbstractRunJob;

/** 驗證執行緒池生命週期、排程與佇列摘要。 */
public class ThreadServiceImplTest {
	private ThreadServiceImpl service;
	private ScheduledThreadPoolExecutor pool;

	@After
	public void shutdown() {
		if (pool != null) {
			pool.shutdownNow();
		}
	}

	@Test
	public void initializesTimeoutAndSchedulesBackgroundJobs() throws Exception {
		service = new ThreadServiceImpl(2);
		service.setTimeout(5);
		service.afterPropertiesSet();
		pool = taskPool(service);

		assertTrue(pool.allowsCoreThreadTimeOut());
		assertEquals(5_000, pool.getKeepAliveTime(java.util.concurrent.TimeUnit.MILLISECONDS));
		service.scheduleInBackground(new TestJob("one-shot"), 60);
		service.scheduleFixdInBackground(new TestJob("fixed-delay"), 60, 60);
		service.scheduleRateInBackground(new TestJob("fixed-rate"), 60, 60);
		String queue = service.showInfo();
		assertTrue(queue.contains("one-shot"));
		assertTrue(queue.contains("fixed-delay"));
		assertTrue(queue.contains("fixed-rate"));

		service.setTimeout(0);
		assertFalse(pool.allowsCoreThreadTimeOut());
		service.destroy();
	}

	@Test
	public void executesImmediateJob() throws Exception {
		service = new ThreadServiceImpl(1);
		service.afterPropertiesSet();
		pool = taskPool(service);
		TestJob job = new TestJob("immediate");

		service.executeInBackground(job);
		for (int i = 0; i < 100 && !job.executed; i++) {
			Thread.sleep(10);
		}
		assertTrue(job.executed);
	}

	private static ScheduledThreadPoolExecutor taskPool(ThreadServiceImpl service) throws Exception {
		Field field = ThreadServiceImpl.class.getDeclaredField("taskPool");
		field.setAccessible(true);
		return (ScheduledThreadPoolExecutor) field.get(service);
	}

	private static final class TestJob extends AbstractRunJob {
		private volatile boolean executed;

		private TestJob(String code) {
			super(code);
		}

		@Override
		public void execute() {
			executed = true;
		}
	}
}
