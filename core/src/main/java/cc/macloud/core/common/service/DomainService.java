/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.service.DomainService
   Module Description   : 共用基礎功能：服務介面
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

	/**
	 * 依主鍵取得資料。
	 *
	 * @throws CoreException 資料存取或查詢條件失敗
	 */
	public T get(Serializable oid) throws CoreException;

	/**
	 * 儲存資料。
	 *
	 * @throws CoreException 驗證、資料存取或交易失敗
	 */
	public T save(T entity) throws CoreException;

	/**
	 * 刪除資料。
	 *
	 * @throws CoreException 驗證、資料存取或交易失敗
	 */
	public void delete(T entity) throws CoreException;

	/**
	 * @throws CoreException 資料存取或排序查詢失敗
	 */
	public List<T> getAll(int firstResult, int maxResults, String[] sortOrder) throws CoreException;

	/**
	 * @throws CoreException 資料存取失敗
	 */
	public Number getAllSize() throws CoreException;

	/**
	 * @throws CoreException 查詢條件、分頁或資料存取失敗
	 */
	public List<T> getList(int firstResult, int maxResults, CommonCriteria criteria, String[] sortOrder)
			throws CoreException;

	/**
	 * @throws CoreException 查詢條件或資料存取失敗
	 */
	public Number getListSize(CommonCriteria criteria) throws CoreException;

	/**
	 * @throws CoreException 查詢條件或資料存取失敗
	 */
	public T getSingle(CommonCriteria criteria, String[] sortOrder) throws CoreException;
}
