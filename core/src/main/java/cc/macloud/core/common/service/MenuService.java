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
	public Menu getClone(String menuKey) throws CoreException;
}
