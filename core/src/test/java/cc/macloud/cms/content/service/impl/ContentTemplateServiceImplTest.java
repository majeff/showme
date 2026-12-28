/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.content.service.impl.ContentTemplateServiceImplTest
   Module Description   : CMS 內容樣板服務單元測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.content.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.support.TransactionOperations;

import cc.macloud.cms.content.entity.ContentTemplate;
import cc.macloud.cms.content.entity.ContentTemplateElement;
import cc.macloud.cms.content.service.ContentTemplateService;
import cc.macloud.cms.workflow.service.WorkflowService;
import cc.macloud.core.common.dao.ObjectDao;

/** 驗證內容樣板服務的預設資料初始化契約。 */
public class ContentTemplateServiceImplTest {
	private ContentTemplateServiceImpl service;
	private ObjectDao<ContentTemplate> dao;

	@Before
	@SuppressWarnings("unchecked")
	public void setUp() {
		service = new ContentTemplateServiceImpl();
		dao = mock(ObjectDao.class);
		service.setDao(dao);
		TransactionOperations transactions = mock(TransactionOperations.class);
		org.mockito.Mockito.doAnswer(invocation -> {
			java.util.function.Consumer<org.springframework.transaction.TransactionStatus> action = invocation.getArgument(0);
			action.accept(null);
			return null;
		}).when(transactions).executeWithoutResult(any());
		service.setTransactionOperations(transactions);
	}

	@Test
	public void createsDefaultCompanyAnnouncementTemplate() throws Exception {
		when(dao.get(ContentTemplateService.COMPANY_ANNOUNCEMENT)).thenReturn(null);
		when(dao.saveOrUpdate(any())).thenAnswer(invocation -> invocation.getArgument(0));

		service.afterPropertiesSet();

		ArgumentCaptor<ContentTemplate> saved = ArgumentCaptor.forClass(ContentTemplate.class);
		verify(dao).saveOrUpdate(saved.capture());
		ContentTemplate template = saved.getValue();
		assertEquals(ContentTemplateService.COMPANY_ANNOUNCEMENT, template.getCode());
		assertTrue(template.isContentVC());
		assertEquals(WorkflowService.PUBLISH_DIRECT, template.getWorkflowCode());
		assertEquals(1, template.getElements().size());
		ContentTemplateElement body = template.getElements().get(0);
		assertEquals("body", body.getCode());
		assertEquals("主文", body.getName());
		assertEquals(ContentTemplateElement.Type.RICH, body.getType());
	}

	@Test
	public void keepsExistingCompanyAnnouncementTemplate() throws Exception {
		when(dao.get(ContentTemplateService.COMPANY_ANNOUNCEMENT)).thenReturn(mock(ContentTemplate.class));

		service.afterPropertiesSet();

		verify(dao, never()).saveOrUpdate(any());
	}
}
