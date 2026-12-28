/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.content.service.impl.ContentServiceImplIntegrationTest
   Module Description   : CMS 內容服務 Spring/H2 整合測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.content.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.BeforeClass;
import org.junit.Test;

import cc.macloud.cms.content.entity.Content;
import cc.macloud.cms.content.service.ContentService;
import cc.macloud.cms.content.service.ContentTemplateService;
import cc.macloud.cms.workflow.service.WorkflowService;
import cc.macloud.core.common.utils.SpringCommonTest;

/** 驗證內容服務使用真實 workflow、template 與 H2 DAO 的發佈流程。 */
public class ContentServiceImplIntegrationTest extends SpringCommonTest {
	private static final String WORKFLOW_CODE = WorkflowService.PUBLISH_DIRECT;
	private static final String TEMPLATE_CODE = ContentTemplateService.COMPANY_ANNOUNCEMENT;

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		configCtx();
	}

	@Test
	public void publishesWithDefaultDirectWorkflow() throws Exception {
		assertNotNull(ctx.getBean(WorkflowService.class).get(WORKFLOW_CODE));
		assertNotNull(ctx.getBean(ContentTemplateService.class).get(TEMPLATE_CODE));
		ContentService contentService = ctx.getBean(ContentService.class);
		Content content = contentService.createContent(TEMPLATE_CODE, null);
		content.setTitle("H2 content");
		content.getElements().get("body").setClob("published");
		content = contentService.save(content);

		content = contentService.publish(content, "publish", null);
		assertEquals(Content.Status.PUBLISH.getCode(), content.getStatus());
		assertEquals("published", content.getElements().get("body").getClob());
		assertNotNull(contentService.get(content.getUuid()));
	}
}
