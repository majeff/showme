/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.event.service.impl.BatchEventServiceImplIntegrationTest
   Module Description   : Batch event Spring/H2 整合測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.event.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.BeforeClass;
import org.junit.Test;

import cc.macloud.core.account.entity.Group;
import cc.macloud.core.account.entity.User;
import cc.macloud.core.account.service.GroupService;
import cc.macloud.core.account.service.UserService;
import cc.macloud.core.common.entity.Option;
import cc.macloud.core.common.utils.SpringCommonTest;
import cc.macloud.core.event.entity.BatchDetail;
import cc.macloud.core.event.entity.BatchEvent;
import cc.macloud.core.event.service.BatchEventService;

/** 驗證批次事件在 Spring、H2 與實際 UserService 下的執行 coupling。 */
public class BatchEventServiceImplIntegrationTest extends SpringCommonTest {
	@BeforeClass
	public static void setUpBeforeClass() {
		configCtx();
	}

	@Test
	public void executesContextUpdateThroughActualServiceAndDao() throws Exception {
		String suffix = String.valueOf(System.nanoTime());
		String groupCode = "BATCH-" + suffix;
		String loginId = "batch-user-" + suffix;
		Group group = ctx.getBean(GroupService.class).save(new Group(groupCode, "Batch integration"));
		UserService userService = ctx.getBean(UserService.class);
		User user = userService.createUser(new User(loginId), "initial-secret", group.getCode(), false);
		user.setNameNative("Old Name");
		userService.save(user);

		String json = "{\"entity\":\"cc.macloud.core.account.entity.User\",\"type\":\"UPDATE\","
				+ "\"editAttributes\":\"nameNative\",\"executeGet\":\"get\"}";
		BatchEvent event = new BatchEvent(new Option("batch-" + suffix, "batch", null, 1,
				"CTX:userService.save", json));
		BatchEventService batchEventService = ctx.getBean(BatchEventService.class);
		event = batchEventService.save(event);
		BatchDetail detail = new BatchDetail(event);
		detail.setDataKey(loginId);
		detail.addDataOld("nameNative", "Old Name");
		detail.addDataNew("nameNative", "Updated Name");

		batchEventService.executeJob(detail);
		assertTrue(detail.getExecuteStatus());
		assertEquals("Updated Name", userService.get(loginId).getNameNative());
	}
}
