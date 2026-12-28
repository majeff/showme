/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.content.service.ContentTemplateService
   Module Description   : CMS 內容管理：服務介面
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.content.service;

import cc.macloud.cms.content.entity.ContentTemplate;
import cc.macloud.core.common.service.DomainService;

/**
 * @author jeffma
 *
 */
public interface ContentTemplateService extends DomainService<ContentTemplate> {

	public static final String COMPANY_ANNOUNCEMENT = "COMP_ANNOUNCE";
}
