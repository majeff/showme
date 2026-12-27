/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.content.service.impl.ContentServiceImplTest
   Module Description   : CMS 內容服務單元測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.content.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

import cc.macloud.cms.content.entity.Content;
import cc.macloud.cms.content.entity.ContentTemplate;
import cc.macloud.cms.content.entity.ContentTemplateElement;
import cc.macloud.cms.content.service.ContentTemplateService;
import cc.macloud.cms.workflow.entity.FlowAction;
import cc.macloud.cms.workflow.entity.FlowNode;
import cc.macloud.cms.workflow.service.WorkflowService;
import cc.macloud.core.common.dao.ObjectDao;
import cc.macloud.core.common.utils.dao.CommonCriteria;

/** 驗證內容服務的建立、狀態轉換、刪除與查詢過濾。 */
public class ContentServiceImplTest {
	private ContentServiceImpl service;
	private ObjectDao<Content> dao;
	private ContentTemplateService templateService;
	private WorkflowService workflowService;
	private ContentTemplate template;

	@Before
	@SuppressWarnings("unchecked")
	public void setUp() throws Exception {
		service = new ContentServiceImpl();
		dao = mock(ObjectDao.class);
		templateService = mock(ContentTemplateService.class);
		workflowService = mock(WorkflowService.class);
		service.setDao(dao);
		setField(service, "contentTemplateService", templateService);
		setField(service, "workflowService", workflowService);

		template = new ContentTemplate("NEWS", "news", false, "FLOW");
		template.addElement(new ContentTemplateElement("title", "title", "title",
				ContentTemplateElement.Type.TEXT));
		when(templateService.get("NEWS")).thenReturn(template);
	}

	@Test
	public void createsElementsFromTemplate() throws Exception {
		Content content = service.createContent("NEWS", null);
		assertEquals("NEWS", content.getTemplateCode());
		assertTrue(content.getElements().containsKey("title"));
		assertSame(content, content.getElements().get("title").getContent());
	}

	@Test
	public void savesContentDirectlyWithoutVersionControl() throws Exception {
		Content content = new Content(template);
		when(dao.saveOrUpdate(content)).thenReturn(content);
		assertSame(content, service.save(content));
		verify(dao).saveOrUpdate(content);
	}

	@Test
	public void versionControlledPublishCreatesAndLinksDraft() throws Exception {
		ContentTemplate versioned = new ContentTemplate("NEWS", "news", true, "FLOW");
		versioned.addElement(new ContentTemplateElement("title", "title", "title",
				ContentTemplateElement.Type.TEXT));
		when(templateService.get("NEWS")).thenReturn(versioned);
		Content published = new Content(versioned);
		published.setUuid("published-id");
		published.setStatus(Content.Status.PUBLISH.getCode());
		published.getElements().get("title").setValue("published title");
		when(dao.saveOrUpdate(any())).thenAnswer(invocation -> {
			Content value = invocation.getArgument(0);
			if ("published-id".equals(value.getParentUuid())) {
				value.setUuid("draft-id");
			}
			return value;
		});
		when(dao.get("published-id")).thenReturn(published);

		Content draft = service.save(published);
		assertEquals("published-id", draft.getParentUuid());
		assertEquals("published title", draft.getElements().get("title").getValue());
		assertEquals("draft-id", published.getChildUuid());
		verify(dao).saveOrUpdate(draft);
		verify(dao).saveOrUpdate(published);
	}

	@Test
	public void deletesRelatedDraftAndSoftDeletesPublishedContent() throws Exception {
		Content child = new Content(template);
		child.setUuid("child");
		Content published = new Content(template);
		published.setStatus(Content.Status.PUBLISH.getCode());
		published.setChildUuid("child");
		when(dao.get("child")).thenReturn(child);
		when(dao.saveOrUpdate(published)).thenReturn(published);

		service.delete(published);
		assertTrue(published.isDelete());
		verify(dao).delete(child);
		verify(dao).saveOrUpdate(published);
	}

	@Test
	public void clearsParentChildLinkBeforeDeletingDraft() throws Exception {
		Content parent = new Content(template);
		parent.setChildUuid("draft");
		Content draft = new Content(template);
		draft.setParentUuid("parent");
		when(dao.get("parent")).thenReturn(parent);

		service.delete(draft);
		assertNull(parent.getChildUuid());
		verify(dao).saveOrUpdate(parent);
		verify(dao).delete(draft);
	}

	@Test
	public void hidesDeletedContent() throws Exception {
		Content deleted = new Content(template);
		deleted.setDelete(true);
		when(dao.get("deleted")).thenReturn(deleted);
		assertNull(service.get("deleted"));
	}

	@Test
	public void addsDeleteFalseToListAndPublishCriteria() throws Exception {
		List<Content> expected = Collections.emptyList();
		when(dao.getListPageable(any(), any(), any(Integer.class), any(Integer.class))).thenReturn(expected);
		when(dao.getListSize(any())).thenReturn(0);

		assertSame(expected, service.getList(0, 10, null, null));
		assertEquals(0, service.getListSize(null).intValue());
		assertNull(service.getSingle(new CommonCriteria(), null));
		assertSame(expected, service.getPublish("NEWS", 0, 10, null));
		assertEquals(0, service.getPublishSize("NEWS").intValue());
	}

	@Test
	public void appliesWorkflowActionAndBacksUpFirstPublication() throws Exception {
		Content content = new Content(template);
		content.setUuid("content");
		content.setStatus(Content.Status.EDITING.getCode());
		FlowNode editing = mock(FlowNode.class);
		FlowAction action = mock(FlowAction.class);
		FlowNode published = mock(FlowNode.class);
		when(action.getCode()).thenReturn("PUBLISH");
		when(action.getActionNode()).thenReturn(published);
		when(published.getStatus()).thenReturn(Content.Status.PUBLISH.getCode());
		when(editing.getActions()).thenReturn(Collections.singletonList(action));
		Map<String, FlowNode> nodes = new LinkedHashMap<>();
		nodes.put(Content.Status.EDITING.getCode(), editing);
		when(workflowService.getNodes("FLOW")).thenReturn(nodes);
		when(dao.saveOrUpdate(any())).thenAnswer(invocation -> invocation.getArgument(0));

		Content result = service.publish(content, "PUBLISH", null);
		assertSame(content, result);
		assertEquals(Content.Status.PUBLISH.getCode(), content.getStatus());
	}

	@Test
	public void mergesPublishedDraftBackIntoParent() throws Exception {
		Content parent = new Content(template);
		parent.setUuid("parent-id");
		parent.setChildUuid("draft-id");
		Content draft = new Content(template);
		draft.setUuid("draft-id");
		draft.setParentUuid("parent-id");
		draft.setStatus(Content.Status.EDITING.getCode());
		draft.setTitle("updated");
		draft.getElements().get("title").setValue("updated title");
		FlowNode editing = mock(FlowNode.class);
		FlowAction action = mock(FlowAction.class);
		FlowNode published = mock(FlowNode.class);
		when(action.getCode()).thenReturn("PUBLISH");
		when(action.getActionNode()).thenReturn(published);
		when(published.getStatus()).thenReturn(Content.Status.PUBLISH.getCode());
		when(editing.getActions()).thenReturn(Collections.singletonList(action));
		Map<String, FlowNode> nodes = new LinkedHashMap<>();
		nodes.put(Content.Status.EDITING.getCode(), editing);
		when(workflowService.getNodes("FLOW")).thenReturn(nodes);
		when(dao.get("parent-id")).thenReturn(parent);
		when(dao.saveOrUpdate(any())).thenAnswer(invocation -> invocation.getArgument(0));

		Content result = service.publish(draft, "PUBLISH", null);
		assertSame(parent, result);
		assertEquals("updated", parent.getTitle());
		assertEquals("updated title", parent.getElements().get("title").getValue());
		assertNull(parent.getChildUuid());
		assertTrue(draft.isDelete());
		verify(dao).saveOrUpdate(parent);
		verify(dao).saveOrUpdate(draft);
	}

	@Test
	public void keepsStatusWhenWorkflowActionDoesNotMatch() throws Exception {
		Content content = new Content(template);
		content.setStatus(Content.Status.EDITING.getCode());
		FlowNode editing = mock(FlowNode.class);
		FlowAction action = mock(FlowAction.class);
		when(action.getCode()).thenReturn("REJECT");
		when(editing.getActions()).thenReturn(Collections.singletonList(action));
		Map<String, FlowNode> nodes = new LinkedHashMap<>();
		nodes.put(Content.Status.EDITING.getCode(), editing);
		when(workflowService.getNodes("FLOW")).thenReturn(nodes);
		when(dao.saveOrUpdate(content)).thenReturn(content);

		assertSame(content, service.publish(content, "PUBLISH", "command"));
		assertEquals(Content.Status.EDITING.getCode(), content.getStatus());
		verify(dao).saveOrUpdate(content);
	}

	@Test
	public void createsMissingParentElementWhenMergingDraft() throws Exception {
		Content parent = new Content(template);
		parent.setUuid("parent-id");
		parent.setChildUuid("draft-id");
		parent.getElements().clear();
		Content draft = new Content(template);
		draft.setUuid("draft-id");
		draft.setParentUuid("parent-id");
		draft.setStatus(Content.Status.EDITING.getCode());
		draft.getElements().get("title").setValue("new value");
		FlowNode editing = mock(FlowNode.class);
		FlowAction action = mock(FlowAction.class);
		FlowNode published = mock(FlowNode.class);
		when(action.getCode()).thenReturn("PUBLISH");
		when(action.getActionNode()).thenReturn(published);
		when(published.getStatus()).thenReturn(Content.Status.PUBLISH.getCode());
		when(editing.getActions()).thenReturn(Collections.singletonList(action));
		when(workflowService.getNodes("FLOW"))
				.thenReturn(Collections.singletonMap(Content.Status.EDITING.getCode(), editing));
		when(dao.get("parent-id")).thenReturn(parent);
		when(dao.saveOrUpdate(any())).thenAnswer(invocation -> invocation.getArgument(0));

		assertSame(parent, service.publish(draft, "PUBLISH", null));
		assertEquals("new value", parent.getElements().get("title").getValue());
	}

	private void setField(Object target, String name, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}
}
