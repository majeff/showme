/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.service.RoleService
   Module Description   : 帳號與授權：服務介面
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.service;

import cc.macloud.core.account.entity.Role;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.DomainService;

public interface RoleService extends DomainService<Role> {

	public static final String SYSTEM_ADMIN = "SYSTEM_ADM";

	/**
	 * 依角色代碼與型別取得角色。
	 *
	 * @throws CoreException 查詢條件或資料存取失敗
	 */
	public Role get(String key, Role.Type type) throws CoreException;
}
