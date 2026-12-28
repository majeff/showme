/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.service.PermissionService
   Module Description   : 帳號與授權：服務介面
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.service;

import cc.macloud.core.account.entity.Permission;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.DomainService;

/**
 * @author jeffma
 */
public interface PermissionService extends DomainService<Permission> {

	public static final String LOGIN_KEY = "USER";
	public static final String ADMIN_KEY = "ADM";
	public static final String LOGIN_NAME = Permission.Type.SYSTEM.name() + "_" + LOGIN_KEY;
	public static final String ADMIN_NAME = Permission.Type.SYSTEM.name() + "_" + ADMIN_KEY;

	/**
	 * 刪除權限；系統保留型別不可刪除。
	 *
	 * @param entity 權限
	 * @throws CoreException `errors.core.account.permission.deleteDenied`：權限型別不是 OTHER
	 */
	@Override
	public void delete(Permission entity) throws CoreException;

	/**
	 * 依權限代碼與型別取得權限。
	 *
	 * @throws CoreException 查詢條件或資料存取失敗
	 */
	public Permission get(String key, Permission.Type type) throws CoreException;
}
