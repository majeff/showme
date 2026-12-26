/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.service.DomainService
   Module Description   : 共用基礎功能：服務介面

   Date Created      : 2008/12/19
   Original Author   : jeffma
   Team              :
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.service;

import java.io.Serializable;
import java.util.List;

import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.utils.dao.CommonCriteria;

/**
 * @author jeffma
 *
 */
public interface DomainService<T> {

	public T get(Serializable oid) throws CoreException;

	public T save(T entity) throws CoreException;

	public void delete(T entity) throws CoreException;

	public List<T> getAll(int firstResult, int maxResults, String[] sortOrder) throws CoreException;

	public Number getAllSize() throws CoreException;

	public List<T> getList(int firstResult, int maxResults, CommonCriteria criteria, String[] sortOrder)
			throws CoreException;

	public Number getListSize(CommonCriteria criteria) throws CoreException;

	public T getSingle(CommonCriteria criteria, String[] sortOrder) throws CoreException;
}
