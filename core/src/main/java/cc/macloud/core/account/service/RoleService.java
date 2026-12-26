/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.service.RoleService
   Module Description   : 帳號與授權：服務介面

   Date Created      : 2008/4/16
   Original Author   : jeffma
   Team              :
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.service;

import cc.macloud.core.account.entity.Role;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.DomainService;

public interface RoleService extends DomainService<Role> {

	public Role get(String key, Role.Type type) throws CoreException;
}
