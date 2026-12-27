/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.service.MenuService
   Module Description   : 共用基礎功能：服務介面
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.service;

import cc.macloud.core.common.entity.Menu;
import cc.macloud.core.common.exception.CoreException;

/**
 * @author jeff.ma
 *
 */
public interface MenuService extends DomainService<Menu> {
	/**
	 * 載入選單複本。
	 *
	 * @param menuKey 選單代碼
	 * @return 複製後的選單；不存在時回傳 null
	 * @throws CoreException 選單物件無法複製
	 */
	public Menu getClone(String menuKey) throws CoreException;
}
