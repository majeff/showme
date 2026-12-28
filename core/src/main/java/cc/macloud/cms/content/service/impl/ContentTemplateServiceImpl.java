/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.content.service.impl.ContentTemplateServiceImpl
   Module Description   : CMS 內容管理：服務實作
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.content.service.impl;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.transaction.support.TransactionOperations;

import cc.macloud.cms.content.entity.ContentTemplate;
import cc.macloud.cms.content.entity.ContentTemplateElement;
import cc.macloud.cms.content.service.ContentTemplateService;
import cc.macloud.cms.workflow.service.WorkflowService;
import cc.macloud.core.common.service.impl.DomainServiceImpl;

/**
 * @author jeffma
 *
 */
public class ContentTemplateServiceImpl extends DomainServiceImpl<ContentTemplate>
		implements ContentTemplateService, InitializingBean {

	private TransactionOperations transactionOperations;

	/**
	 * @param transactionOperations 設定初始化使用的交易操作
	 */
	public void setTransactionOperations(TransactionOperations transactionOperations) {
		this.transactionOperations = transactionOperations;
	}

	/**
	 * 初始化內部公告樣板。
	 */
	@Override
	public void afterPropertiesSet() throws Exception {
		transactionOperations.executeWithoutResult(status -> {
			if (getDao().get(ContentTemplateService.COMPANY_ANNOUNCEMENT) != null) {
				return;
			}
			ContentTemplate template = new ContentTemplate(ContentTemplateService.COMPANY_ANNOUNCEMENT, "內部公告", true,
					WorkflowService.PUBLISH_DIRECT);
			template.addElement(new ContentTemplateElement("body", "主文", "主文", ContentTemplateElement.Type.RICH));
			getDao().saveOrUpdate(template);
		});
	}
}
