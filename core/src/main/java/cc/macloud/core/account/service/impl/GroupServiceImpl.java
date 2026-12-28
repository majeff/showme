/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.service.impl.GroupServiceImpl
   Module Description   : 帳號與授權：服務實作
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.service.impl;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import cc.macloud.core.account.entity.Group;
import cc.macloud.core.account.entity.Permission;
import cc.macloud.core.account.service.GroupService;
import cc.macloud.core.account.service.PermissionService;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.impl.DomainServiceImpl;

/**
 * @author jeffma
 */
public class GroupServiceImpl extends DomainServiceImpl<Group> implements GroupService, InitializingBean {

	@Autowired
	private PermissionService permissionService;
	private TransactionOperations transactionOperations;

	/** default constructors */
	public GroupServiceImpl() {
		super();
		setDefaultSort(new String[] { "type asc", "code asc" });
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
	 * 初始化系統群組。
	 */
	@Override
	public void afterPropertiesSet() throws Exception {
		transactionOperations.executeWithoutResult(status -> {
			if (getDao().get(GroupService.SYSTEM_GROUP) == null) {
				Group group = new Group(GroupService.SYSTEM_GROUP, "系統");
				group.getRole().addPermission(permissionService.get("USER", Permission.Type.SYSTEM));
				getDao().saveOrUpdate(group);
			}
		});
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.common.service.impl.DomainServiceImpl#save(java.lang.Object)
	 */
	@Override
	@Transactional(readOnly = false)
	public Group save(Group entity) throws CoreException {
		entity.getManager().setDescription(entity.getDescription() + " 部門主管");
		entity.getManager().getMainPermission().setDescription(entity.getDescription() + " 部門主管權限");
		entity.getRole().setDescription(entity.getDescription() + " 部門成員");
		entity.getRole().getMainPermission().setDescription(entity.getDescription() + " 部門成員權限");
		return super.save(entity);
	}
}
