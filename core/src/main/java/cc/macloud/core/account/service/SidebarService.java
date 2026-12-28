/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.service.SidebarService
   Module Description   : 帳號與授權：服務介面
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.service;

import java.util.Date;
import java.util.List;

import cc.macloud.core.account.entity.Sidebar;
import cc.macloud.core.account.entity.User;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.DomainService;

/**
 * @author jeffma
 *
 */
public interface SidebarService extends DomainService<Sidebar> {

	public static final String SYSTEM_ROOT = "Y000";
	public static final String COMPANY_ANNOUNCEMENT = "Y100";
	public static final String ACCOUNT_MANAGEMENT = "Y200";
	public static final String LOGOUT = "Z000";

	/**
	 * 建立 user 的 sidebar HTML 資料
	 *
	 * @param user
	 * @return sidebar html
	 * @throws CoreException 樣板或資料存取失敗
	 */
	public String buildSidebar(User user);

	/**
	 * 取得已產生或重新產生的使用者 sidebar。
	 *
	 * @throws CoreException 樣板或資料存取失敗
	 */
	public String getSidebar(User user);

	/**
	 * 取得第一層的 Sidebar 物件（parent=null）
	 *
	 * @return 第一層 sidebar
	 * @throws CoreException 資料存取或查詢失敗
	 */
	public List<Sidebar> getTop();

	public Date getLastModify();

	/**
	 * 更新 sidebar 最後修改時間。
	 *
	 * @throws CoreException 資料存取或查詢失敗
	 */
	public void checkLastModify();
}
