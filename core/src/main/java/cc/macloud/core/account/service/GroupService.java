/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.service.GroupService
   Module Description   : 帳號與授權：服務介面
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.service;

import cc.macloud.core.account.entity.Group;
import cc.macloud.core.common.service.DomainService;

/**
 * @author jeffma
 */
public interface GroupService extends DomainService<Group> {

	public static final String SYSTEM_GROUP = "A-00-000-000";
}
