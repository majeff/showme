/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.content.web.ContentTemplateActionTest
   Module Description   : CMS 內容樣板 controller 單元測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.content.web;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.Collections;

import org.junit.Before;
import org.junit.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

import cc.macloud.cms.content.entity.Content;
import cc.macloud.cms.content.entity.ContentTemplate;
import cc.macloud.cms.content.entity.ContentTemplateElement;
import cc.macloud.cms.content.service.ContentTemplateService;
import cc.macloud.cms.workflow.service.WorkflowService;
import cc.macloud.core.common.entity.SimplePager;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.utils.dao.CommonCriteria;

/** 驗證內容樣板 controller 的查詢、編輯、元素合併與 service 委派。 */
public class ContentTemplateActionTest {
	private ContentTemplateAction action;
	private ContentTemplateService templateService;
	private WorkflowService workflowService;
	private ContentTemplate template;

	@Before
	public void setUp() throws Exception {
		action = new ContentTemplateAction();
		templateService = mock(ContentTemplateService.class);
		workflowService = mock(WorkflowService.class);
		setField(action, "contentTemplateService", templateService);
		setField(action, "workflowService", workflowService);
		template = new ContentTemplate("NEWS", "News", false, "FLOW");
		template.addElement(element("body", "Body"));
		when(templateService.get("NEWS")).thenReturn(template);
		when(workflowService.getNodes("FLOW")).thenReturn(Collections.emptyMap());
	}

	@Test
	public void returnsListAndSearchModels() throws Exception {
		ExtendedModelMap listModel = new ExtendedModelMap();
		assertEquals("content.content.list", action.list(listModel));
		assertNull(listModel.get("objs"));

		SimplePager pager = new SimplePager();
		Content query = new Content();
		query.setTitle("news");
		when(templateService.getListSize(any())).thenReturn(1L);
		when(templateService.getList(anyInt(), anyInt(), any(), any())).thenReturn(Collections.singletonList(template));
		ExtendedModelMap searchModel = new ExtendedModelMap();
		assertEquals("content.content.list",
				action.search(pager, query, "false", errors(query, "qryForm"), searchModel));
		assertEquals(1L, pager.getTotalSize());
		assertEquals(1, ((java.util.List<?>) searchModel.get("objs")).size());
	}

	@Test
	public void rejectsMissingTemplateForReadAndDeleteActions() {
		ExtendedModelMap model = new ExtendedModelMap();
		Content form = new Content();
		assertEquals("errors.core.common.template.missing",
				assertThrows(CoreException.class, () -> action.view("MISSING", model)).getMessage());
		assertEquals("errors.core.common.template.missing", assertThrows(CoreException.class,
				() -> action.edit("MISSING", form, errors(form, "content"), model)).getMessage());
		assertEquals("errors.core.common.template.missing", assertThrows(CoreException.class,
				() -> action.create("MISSING", form, errors(form, "content"), model)).getMessage());
		assertEquals("errors.core.common.template.missing",
				assertThrows(CoreException.class, () -> action.delete("MISSING", model)).getMessage());
	}

	@Test
	public void loadsViewEditAndCreateModels() {
		ExtendedModelMap viewModel = new ExtendedModelMap();
		assertEquals("content.content.view", action.view("NEWS", viewModel));
		assertSame(template, viewModel.get("template"));

		ExtendedModelMap editModel = new ExtendedModelMap();
		assertEquals("content.content.edit",
				action.edit("NEWS", new Content(), errors(new Content(), "content"), editModel));
		assertSame(template, editModel.get("template"));

		ExtendedModelMap createModel = new ExtendedModelMap();
		assertEquals("content.content.edit",
				action.create("NEWS", new Content(), errors(new Content(), "content"), createModel));
		assertSame(template, createModel.get("template"));
	}

	@Test
	public void savesExistingTemplateAndMergesElements() throws Exception {
		ContentTemplate form = new ContentTemplate("NEWS", "Updated", false, "FLOW");
		ContentTemplateElement existing = element("body", "Updated body");
		ContentTemplateElement added = element("summary", "Summary");
		form.addElement(existing);
		form.addElement(added);
		when(templateService.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
		ExtendedModelMap model = new ExtendedModelMap();

		assertEquals("content.content.view", action.save("NEWS", form, errors(form, "template"), model));
		ContentTemplate saved = (ContentTemplate) model.get("template");
		assertEquals(2, saved.getElements().size());
		assertEquals("Updated body", saved.getElements().get(0).getDescription());
		assertEquals("summary", saved.getElements().get(1).getCode());
		verify(templateService).save(saved);
	}

	@Test
	public void savesNewTemplate() throws Exception {
		ContentTemplate form = new ContentTemplate("NEW", "New", false, "FLOW");
		form.addElement(element("body", "Body"));
		when(templateService.get("NEW")).thenReturn(null);
		when(templateService.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
		ExtendedModelMap model = new ExtendedModelMap();
		assertEquals("content.content.view", action.save("NEW", form, errors(form, "template"), model));
		assertEquals("NEW", ((ContentTemplate) model.get("template")).getCode());
	}

	@Test
	public void delegatesDelete() throws Exception {
		ExtendedModelMap model = new ExtendedModelMap();
		assertEquals("content.content.list", action.delete("NEWS", model));
		verify(templateService).delete(template);
	}

	@Test
	public void buildsActiveAndInactiveSearchCriteria() throws Exception {
		Content query = new Content();
		when(templateService.getListSize(any())).thenReturn(0L);
		when(templateService.getList(anyInt(), anyInt(), any(), any())).thenReturn(Collections.emptyList());
		ArgumentCaptor<CommonCriteria> criteria = ArgumentCaptor.forClass(CommonCriteria.class);

		action.search(new SimplePager(), query, "true", errors(query, "qryForm"), new ExtendedModelMap());
		verify(templateService).getListSize(criteria.capture());
		assertEquals(java.security.KeyRep.Type.PUBLIC.name(), criteria.getValue().getEq().get("status"));

		action.search(new SimplePager(), query, "false", errors(query, "qryForm"), new ExtendedModelMap());
		verify(templateService, org.mockito.Mockito.times(2)).getListSize(criteria.capture());
		assertEquals(java.security.KeyRep.Type.PUBLIC.name(), criteria.getValue().getNe().get("status"));
	}

	@Test
	public void removesElementsMissingFromSubmittedTemplate() throws Exception {
		ContentTemplate existing = new ContentTemplate("NEWS", "News", false, "FLOW");
		existing.addElement(element("body", "Body"));
		existing.addElement(element("legacy", "Legacy"));
		when(templateService.get("NEWS")).thenReturn(existing);
		when(templateService.save(existing)).thenReturn(existing);
		ContentTemplate form = new ContentTemplate("NEWS", "News", false, "FLOW");
		form.addElement(element("body", "Updated body"));

		action.save("NEWS", form, errors(form, "template"), new ExtendedModelMap());
		assertEquals(1, existing.getElements().size());
		assertEquals("body", existing.getElements().get(0).getCode());
		verify(templateService).save(existing);
	}

	private ContentTemplateElement element(String code, String description) {
		return new ContentTemplateElement(code, code, description, ContentTemplateElement.Type.TEXT);
	}

	private Errors errors(Object target, String name) {
		return new BeanPropertyBindingResult(target, name);
	}

	private void setField(Object target, String name, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}
}
