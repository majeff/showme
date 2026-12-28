/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.service.impl.PermissionServiceImpl
   Module Description   : 帳號與授權：服務實作
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.service.impl;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import cc.macloud.core.account.entity.Permission;
import cc.macloud.core.account.entity.Permission.Type;
import cc.macloud.core.account.service.PermissionService;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.impl.DomainServiceImpl;

/**
 * @author jeffma
 *
 */
public class PermissionServiceImpl extends DomainServiceImpl<Permission>
		implements PermissionService, InitializingBean {

	private TransactionOperations transactionOperations;

	/** default constructors */
	public PermissionServiceImpl() {
		super();
		setDefaultSort(new String[] { "type asc", "key asc" });
	}

	/**
	 * @param transactionOperations 設定初始化使用的交易操作
	 */
	public void setTransactionOperations(TransactionOperations transactionOperations) {
		this.transactionOperations = transactionOperations;
	}

	/**
	 * 初始化登入及系統管理權限。
	 */
	@Override
	public void afterPropertiesSet() throws Exception {
		transactionOperations.executeWithoutResult(status -> {
			ensurePermission(PermissionService.LOGIN_KEY, "可登入會員");
			ensurePermission(PermissionService.ADMIN_KEY, "系統管理員");
		});
	}

	private void ensurePermission(String key, String description) {
		if (getDao().get((Permission.Type.SYSTEM.name() + "_" + key).toUpperCase()) == null) {
			getDao().saveOrUpdate(new Permission(key, description, Permission.Type.SYSTEM));
		}
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.common.service.impl.DomainServiceImpl#delete(java.lang.Object)
	 */
	@Override
	@Transactional(readOnly = false)
	public void delete(Permission entity) throws CoreException {
		if (!Permission.Type.OTHER.equals(entity.getType())) {
			throw new CoreException("errors.core.account.permission.deleteDenied", entity.getKey(), entity.getType().toString());
		}
		super.delete(entity);
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.account.service.PermissionService#get(java.lang.String,
	 * cc.macloud.core.account.entity.Permission.Type)
	 */
	public Permission get(String key, Type type) throws CoreException {
		return this.get((type.name() + "_" + key).toUpperCase());
	}
}
