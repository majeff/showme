/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.service.impl.RoleServiceImpl
   Module Description   : 帳號與授權：服務實作
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.service.impl;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import cc.macloud.core.account.entity.Permission;
import cc.macloud.core.account.entity.Role;
import cc.macloud.core.account.entity.Role.Type;
import cc.macloud.core.account.service.PermissionService;
import cc.macloud.core.account.service.RoleService;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.impl.DomainServiceImpl;

/**
 * @author jeffma
 *
 */
public class RoleServiceImpl extends DomainServiceImpl<Role> implements RoleService, InitializingBean {

	@Autowired
	private PermissionService permissionService;
	private TransactionOperations transactionOperations;

	/** default constructors */
	public RoleServiceImpl() {
		super();
		setDefaultSort(new String[] { "type asc", "key asc" });
	}

	/**
	 * @param permissionService 設定權限服務
	 */
	public void setPermissionService(PermissionService permissionService) {
		this.permissionService = permissionService;
	}

	/**
	 * @param transactionOperations 設定初始化使用的交易操作
	 */
	public void setTransactionOperations(TransactionOperations transactionOperations) {
		this.transactionOperations = transactionOperations;
	}

	/**
	 * 初始化系統管理員角色。
	 */
	@Override
	public void afterPropertiesSet() throws Exception {
		transactionOperations.executeWithoutResult(status -> {
			if (getDao().get(RoleService.SYSTEM_ADMIN) == null) {
				Role role = new Role("ADM", "系統管理員", Role.Type.SYSTEM);
				role.addPermission(permissionService.get("USER", Permission.Type.SYSTEM));
				role.addPermission(permissionService.get("ADM", Permission.Type.SYSTEM));
				getDao().saveOrUpdate(role);
			}
		});
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.account.service.RoleService#get(java.lang.String,
	 * cc.macloud.core.account.entity.Role.Type)
	 */
	public Role get(String key, Type type) throws CoreException {
		return this.get((type.name() + "_" + key).toUpperCase());
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.common.service.impl.DomainServiceImpl#save(java.lang.Object)
	 */
	@Override
	@Transactional(readOnly = false)
	public Role save(Role entity) throws CoreException {
		entity.getMainPermission().setDescription(entity.getDescription() + " 權限");
		return super.save(entity);
	}
}
