/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.service.UserService
   Module Description   : 帳號與授權：服務介面
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.service;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetailsService;

import cc.macloud.core.account.entity.Permission;
import cc.macloud.core.account.entity.Role;
import cc.macloud.core.account.entity.User;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.DomainService;
import cc.macloud.core.common.utils.dao.CommonCriteria;

/**
 * @author jeffma
 */
public interface UserService extends DomainService<User>, UserDetailsService {

	public static final String ADMIN_LOGIN = "admin";
	public static final int ADMIN_PASSWORD_LENGTH = 12;

	/**
	 * 儲存使用者並重新計算權限。
	 *
	 * @param entity 使用者
	 * @return 已儲存的使用者
	 * @throws CoreException `errors.core.account.user.permissionDenied`：使用者群組不在允許公司範圍
	 */
	@Override
	public User save(User entity) throws CoreException;

	/**
	 * 變更密碼
	 *
	 * @param user
	 * @param newPassword
	 * @param oldPassword
	 * @throws CoreException
	 *            `errors.core.account.user.invalidPassword`：舊密碼不正確<br>
	 *            `errors.core.account.user.missing`：使用者不存在<br>
	 *            `errors.core.account.user.invalidStatus`：帳號狀態不允許變更密碼
	 */
	public User changePassword(User user, String newPassword, String oldPassword) throws CoreException;

	/**
	 * @param user
	 * @param isSendEmail
	 *           是否寄送電子郵件
	 * @return
	 * @throws CoreException 若密碼持久化或郵件儲存失敗
	 */
	public User resetPassword(User user, String password, boolean isSendEmail) throws CoreException;

	/**
	 * 驗證密碼
	 *
	 * @param user
	 * @param password
	 * @param targetIP
	 * @return
	 * @throws CoreException
	 */
	public boolean validatePassword(User user, String password) throws CoreException;

	/**
	 * 建立使用者並設定群組、角色與權限。
	 *
	 * @param entity 使用者資料
	 * @param password 初始密碼；空白時自動產生
	 * @param groupCode 所屬群組代碼
	 * @param isSendEmail 是否寄送建立通知
	 * @return 已儲存的使用者
	 * @throws CoreException
	 *             `errors.core.account.user.permissionDenied`：群組不在允許範圍；
	 *             使用者重複或群組不存在時亦拋出例外
	 */
	public User createUser(User entity, String password, String groupCode, boolean isSendEmail) throws CoreException;

	public List<User> getByRole(String roleKey, Role.Type type, String groupCode) throws CoreException;

	public List<User> getByPermission(String permissionKey, Permission.Type type, String groupCode) throws CoreException;

	/**
	 * @param groupKey
	 * @return
	 * @throws CoreException
	 */
	public List<User> getByGroup(String groupKey) throws CoreException;

	public String getRandPassword();

	public List<User> getListByRole(int firstResult, int maxResults, CommonCriteria criteria, String[] sortOrder,
			Role.Type roleType, String roleKey) throws CoreException;

	public Number getListSizeByRole(CommonCriteria criteria, Role.Type roleType, String roleKey) throws CoreException;

}
