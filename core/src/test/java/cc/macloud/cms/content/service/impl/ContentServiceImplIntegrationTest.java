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
import cc.macloud.cms.content.entity.ContentTemplate;
import cc.macloud.cms.content.entity.ContentTemplateElement;
import cc.macloud.cms.content.service.ContentService;
import cc.macloud.cms.content.service.ContentTemplateService;
import cc.macloud.cms.workflow.entity.FlowAction;
import cc.macloud.cms.workflow.entity.FlowNode;
import cc.macloud.cms.workflow.entity.Workflow;
import cc.macloud.cms.workflow.service.WorkflowService;
import cc.macloud.core.common.utils.SpringCommonTest;

/** 驗證內容服務使用真實 workflow、template 與 H2 DAO 的發佈流程。 */
public class ContentServiceImplIntegrationTest extends SpringCommonTest {
	private static final String WORKFLOW_CODE = "PUBLISH_DIRECT";
	private static final String TEMPLATE_CODE = "CONTENT_H2";

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		configCtx();
		seedPublishDirectWorkflow();
		seedContentTemplate();
	}

	@Test
	public void publishesWithDefaultDirectWorkflow() throws Exception {
		ContentService contentService = ctx.getBean(ContentService.class);
		Content content = contentService.createContent(TEMPLATE_CODE, null);
		content.setTitle("H2 content");
		content.getElements().get("title").setValue("published");
		content = contentService.save(content);

		content = contentService.publish(content, "publish", null);
		assertEquals(Content.Status.PUBLISH.getCode(), content.getStatus());
		assertEquals("published", content.getElements().get("title").getValue());
		assertNotNull(contentService.get(content.getUuid()));
	}

	private static void seedPublishDirectWorkflow() throws Exception {
		WorkflowService workflowService = ctx.getBean(WorkflowService.class);
		Workflow workflow = workflowService.get(WORKFLOW_CODE);
		if (workflow == null) {
			workflow = new Workflow(WORKFLOW_CODE, "直接發佈");
		}
		FlowNode editing = new FlowNode(workflow, Content.Status.EDITING.getDesc(), Content.Status.EDITING.getCode());
		workflow.setStartNode(editing);
		workflow = workflowService.save(workflow);
		FlowNode published = workflowService.saveNode(new FlowNode(workflow, Content.Status.PUBLISH.getDesc(),
				Content.Status.PUBLISH.getCode()));
		workflow.getStartNode().addAction(new FlowAction(published, "publish", "直接發佈"));
		workflowService.save(workflow);
	}

	private static void seedContentTemplate() throws Exception {
		ContentTemplateService templateService = ctx.getBean(ContentTemplateService.class);
		if (templateService.get(TEMPLATE_CODE) == null) {
			ContentTemplate template = new ContentTemplate(TEMPLATE_CODE, "H2 content", false, WORKFLOW_CODE);
			template.addElement(new ContentTemplateElement("title", "title", "", ContentTemplateElement.Type.TEXT));
			templateService.save(template);
		}
	}
}
