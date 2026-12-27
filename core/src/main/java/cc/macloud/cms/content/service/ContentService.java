/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.content.service.ContentService
   Module Description   : CMS 內容管理：服務介面
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.content.service;

import java.util.List;

import cc.macloud.cms.content.entity.Content;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.DomainService;

/**
 * @author jeffma
 *
 */
public interface ContentService extends DomainService<Content> {

	/**
	 * 執行內容流程並發佈內容。
	 *
	 * @throws CoreException 樣板、工作流程或資料存取失敗
	 */
	public Content publish(Content content, String actionCode, String command) throws CoreException;

	/**
	 * 依樣板建立內容草稿。
	 *
	 * @throws CoreException 樣板或資料存取失敗
	 */
	public Content createContent(String templateCode, String categoryUuid) throws CoreException;

	public List<Content> getPublish(String templateCode, int firstResult, int maxResults, String[] sortOrder);

	public Number getPublishSize(String templateCode);
}
