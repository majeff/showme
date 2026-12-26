/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.dao.impl.UserDaoImpl
   Module Description   : 帳號與授權：資料存取實作

   Date Created      : 2009/11/19
   Original Author   : jeff.ma
   Team              :
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.dao.impl;

import java.util.ArrayList;
import java.util.List;

import cc.macloud.core.account.dao.UserDao;
import cc.macloud.core.account.entity.Permission;
import cc.macloud.core.account.entity.Role;
import cc.macloud.core.account.entity.User;
import cc.macloud.core.common.dao.impl.JpaObjectDaoImpl;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.utils.dao.CommonCriteria;
import jakarta.persistence.Query;

/**
 * @author jeff.ma
 *
 */
@SuppressWarnings("unchecked")
public class UserDaoImpl extends JpaObjectDaoImpl<User> implements UserDao {

	public UserDaoImpl() throws ClassNotFoundException {
		super(User.class.getName());
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.account.dao.UserDao#getByRole(cc.macloud.core.
	 * account.entity.Role)
	 */
	public List<User> getByRole(final Role role) throws CoreException {
		return em.createQuery("select u from User u join u.roles r where r = :role order by u.loginId", User.class)
				.setParameter("role", role).getResultList();
	}

	public List<User> getListPageableByRole(final CommonCriteria cri, final String[] sortOrder, final int startNode,
			final int returnSize, Role.Type roleType, String roleKey) throws CoreException {
		if (startNode < 0) {
			throw new CoreException(CoreException.ERROR_DB, "startNode less than zero");
		}

		List<Object> values = new ArrayList<>();
		String hql = "select distinct o " + buildHqlByRole(cri, sortOrder, values, roleType, roleKey);
		Query query = em.createQuery(hql, User.class);
		bindParameters(query, values);
		query.setFirstResult(startNode);
		if (returnSize > 0) {
			query.setMaxResults(returnSize);
		}
		return query.getResultList();
	}

	public Number getListSizeByRole(CommonCriteria cri, Role.Type roleType, String roleKey) throws CoreException {
		List<Object> values = new ArrayList<>();
		String hql = "select count(distinct o) " + buildHqlByRole(cri, null, values, roleType, roleKey);
		Query query = em.createQuery(hql);
		bindParameters(query, values);
		return (Number) query.getSingleResult();
	}

	private String buildHqlByRole(CommonCriteria cri, String[] sortOrder, List<Object> objs, Role.Type roleType,
			String roleKey) {
		CommonCriteria criteria = cri == null ? new CommonCriteria() : cri;
		StringBuffer hql = new StringBuffer(criteria.buildHql(User.class.getName(), sortOrder, objs));
		int fromEnd = hql.indexOf("User o") + "User o".length();
		hql.insert(fromEnd, " join o.roles r");
		StringBuilder filters = new StringBuilder();
		if (roleType != null) {
			filters.append(" r.type = ?").append(objs.size() + 1);
			objs.add(roleType);
		}
		if (roleKey != null) {
			if (filters.length() > 0) {
				filters.append(" and");
			}
			filters.append(" r.key = ?").append(objs.size() + 1);
			objs.add(roleKey);
		}
		if (filters.length() > 0) {
			int whereIndex = hql.indexOf(" where", fromEnd);
			if (whereIndex >= 0) {
				hql.insert(whereIndex + " where".length(), filters + " and");
			} else {
				int orderIndex = hql.indexOf(" order by", fromEnd);
				hql.insert(orderIndex >= 0 ? orderIndex : hql.length(), " where" + filters);
			}
		}
		return hql.toString();
	}

	private void bindParameters(Query query, List<Object> values) {
		for (int i = 0; i < values.size(); i++) {
			query.setParameter(i + 1, values.get(i));
		}
	}

	@Override
	public List<User> getByPermission(Permission p) throws CoreException {
		return (List<User>) em.createQuery("select u from User u join u.roles r join r.permissions p where p = :p", User.class)
				.setParameter("p", p).getResultList();
	}
}
