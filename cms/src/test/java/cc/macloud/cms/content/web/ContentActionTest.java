/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.content.web.ContentActionTest
   Module Description   : CMS 內容 controller 單元測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.content.web;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.Collections;

import org.junit.Before;
import org.junit.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import cc.macloud.cms.content.entity.Content;
import cc.macloud.cms.content.entity.ContentElement;
import cc.macloud.cms.content.entity.ContentTemplate;
import cc.macloud.cms.content.entity.ContentTemplateElement;
import cc.macloud.cms.content.service.ContentService;
import cc.macloud.cms.content.service.ContentTemplateService;
import cc.macloud.cms.workflow.service.WorkflowService;
import cc.macloud.core.common.entity.SimplePager;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.utils.dao.CommonCriteria;

/** 驗證內容 controller 的 model、驗證與 service 委派契約。 */
public class ContentActionTest {
	private ContentAction action;
	private ContentService contentService;
	private ContentTemplateService templateService;
	private WorkflowService workflowService;
	private Validator validator;
	private ContentTemplate template;

	@Before
	public void setUp() throws Exception {
		action = new ContentAction();
		contentService = mock(ContentService.class);
		templateService = mock(ContentTemplateService.class);
		workflowService = mock(WorkflowService.class);
		validator = mock(Validator.class);
		setField(action, "contentService", contentService);
		setField(action, "contentTemplateService", templateService);
		setField(action, "workflowService", workflowService);
		setField(action, "beanValidator", validator);
		template = new ContentTemplate("NEWS", "News", false, "FLOW");
		template.addElement(new ContentTemplateElement("body", "Body", "",
				ContentTemplateElement.Type.TEXT));
		when(templateService.get("NEWS")).thenReturn(template);
		when(workflowService.getNodes("FLOW")).thenReturn(Collections.emptyMap());
	}

	@Test
	public void returnsEmptyListModel() {
		ExtendedModelMap model = new ExtendedModelMap();
		assertEquals("content.content.list", action.list("NEWS", model));
		assertNull(model.get("objs"));
		assertEquals("NEWS", model.get("templateCode"));
	}

	@Test
	public void searchesContentAndPopulatesPager() throws Exception {
		SimplePager pager = new SimplePager();
		Content query = new Content(template);
		query.setTitle("release");
		Content content = new Content(template);
		when(contentService.getListSize(any())).thenReturn(1L);
		when(contentService.getList(any(Integer.class), any(Integer.class), any(), any()))
				.thenReturn(Collections.singletonList(content));
		ExtendedModelMap model = new ExtendedModelMap();

		assertEquals("content.content.list",
				action.search("NEWS", pager, query, "true", errors(query, "qryForm"), model));
		assertEquals(1L, pager.getTotalSize());
		assertEquals(1, ((java.util.List<?>) model.get("objs")).size());
		verify(contentService).getListSize(any());
	}

	@Test
	public void searchesInactiveAndUnfilteredContent() throws Exception {
		when(contentService.getListSize(any())).thenReturn(0L);
		when(contentService.getList(any(Integer.class), any(Integer.class), any(), any()))
				.thenReturn(Collections.emptyList());
		org.mockito.ArgumentCaptor<CommonCriteria> criteria = org.mockito.ArgumentCaptor.forClass(CommonCriteria.class);
		Content query = new Content(template);

		action.search("NEWS", new SimplePager(), query, "false", errors(query, "qryForm"), new ExtendedModelMap());
		verify(contentService).getListSize(criteria.capture());
		assertEquals(java.security.KeyRep.Type.PUBLIC.name(), criteria.getValue().getNe().get("status"));

		action.search("NEWS", new SimplePager(), query, null, errors(query, "qryForm"), new ExtendedModelMap());
		verify(contentService, org.mockito.Mockito.times(2)).getListSize(criteria.capture());
		assertNull(criteria.getValue().getEq().get("status"));
		assertNull(criteria.getValue().getNe());
	}

	@Test
	public void rejectsMissingTemplateInsteadOfReturningNullPointer() {
		ExtendedModelMap model = new ExtendedModelMap();
		Content query = new Content();
		assertEquals("errors.core.common.template.missing", assertThrows(CoreException.class,
				() -> action.list("MISSING", model)).getMessage());
		assertEquals("errors.core.common.template.missing", assertThrows(CoreException.class,
				() -> action.search("MISSING", new SimplePager(), query, null, errors(query, "qryForm"), model))
				.getMessage());
		assertEquals("errors.core.common.template.missing", assertThrows(CoreException.class,
				() -> action.view("MISSING", "id", model)).getMessage());
	}

	@Test
	public void loadsViewEditAndCreateModels() throws Exception {
		Content content = new Content(template);
		when(contentService.get("content-id")).thenReturn(content);
		ExtendedModelMap viewModel = new ExtendedModelMap();
		assertEquals("content.content.view", action.view("NEWS", "content-id", viewModel));
		assertSame(content, viewModel.get("content"));

		ExtendedModelMap editModel = new ExtendedModelMap();
		assertEquals("content.content.edit",
				action.edit("NEWS", "content-id", new Content(), errors(new Content(), "content"), editModel));
		assertSame(content, editModel.get("content"));

		ExtendedModelMap createModel = new ExtendedModelMap();
		assertEquals("content.content.edit",
				action.create("NEWS", new Content(), errors(new Content(), "content"), createModel));
		assertEquals("NEWS", ((Content) createModel.get("content")).getTemplateCode());
	}

	@Test
	public void validationFailureReturnsEditWithoutSaving() throws Exception {
		Content form = new Content(template);
		Errors errors = errors(form, "content");
		doAnswer(invocation -> {
			((Errors) invocation.getArgument(1)).reject("invalid");
			return null;
		}).when(validator).validate(eq(form), any());
		ExtendedModelMap model = new ExtendedModelMap();

		assertEquals("content.content.edit", action.save("NEWS", "", form, errors, model));
		assertSame(form, model.get("content"));
		verify(contentService, never()).save(any());
	}

	@Test
	public void savesNewContentAndCopiesFormElements() throws Exception {
		Content form = new Content(template);
		form.addElement(new ContentElement(form, template.getElements().get(0)));
		form.getElements().get("body").setValue("new body");
		when(contentService.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
		ExtendedModelMap model = new ExtendedModelMap();

		assertEquals("content.content.view", action.save("NEWS", "", form, errors(form, "content"), model));
		Content saved = (Content) model.get("content");
		assertEquals("new body", saved.getElements().get("body").getValue());
		verify(contentService).save(saved);
	}

	@Test
	public void delegatesDeleteAndPublish() throws Exception {
		Content content = new Content(template);
		when(contentService.get("content-id")).thenReturn(content);
		when(contentService.publish(content, "PUBLISH", "release")).thenReturn(content);

		ExtendedModelMap deleteModel = new ExtendedModelMap();
		assertEquals("content.content.list", action.delete("NEWS", "content-id", deleteModel));
		verify(contentService).delete(content);

		ExtendedModelMap publishModel = new ExtendedModelMap();
		assertEquals("content.content.view",
				action.publish("NEWS", "content-id", "PUBLISH", "release", publishModel));
		verify(contentService).publish(content, "PUBLISH", "release");
	}

	@Test
	public void updatesExistingContentWithoutReplacingProtectedFields() throws Exception {
		Content persisted = new Content(template);
		persisted.setUuid("content-id");
		persisted.setStatus(Content.Status.PUBLISH.getCode());
		Content form = new Content(template);
		form.setTitle("updated");
		form.getElements().get("body").setValue("updated body");
		when(contentService.get("content-id")).thenReturn(persisted);
		when(contentService.save(persisted)).thenReturn(persisted);
		ExtendedModelMap model = new ExtendedModelMap();

		assertEquals("content.content.view",
				action.save("NEWS", "content-id", form, errors(form, "content"), model));
		assertEquals("content-id", persisted.getUuid());
		assertEquals("updated", persisted.getTitle());
		assertEquals("updated body", persisted.getElements().get("body").getValue());
		verify(contentService).save(persisted);
	}

	private Errors errors(Object target, String name) {
		return new BeanPropertyBindingResult(target, name);
	}

	private void setField(Object target, String name, Object value) throws Exception {
		Class<?> type = target.getClass();
		Field declared = null;
		while (type != null && declared == null) {
			try {
				declared = type.getDeclaredField(name);
			} catch (NoSuchFieldException ignored) {
				type = type.getSuperclass();
			}
		}
		declared.setAccessible(true);
		declared.set(target, value);
	}
}
