/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.event.service.BatchEventService
   Module Description   : 批次事件：服務介面
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.event.service;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.DomainService;
import cc.macloud.core.event.entity.BatchDetail;
import cc.macloud.core.event.entity.BatchEvent;

/**
 * @author jeffma
 *
 */
public interface BatchEventService extends DomainService<BatchEvent> {

	/**
	 * 取得可操作的批次事件。
	 *
	 * @param oid 批次事件識別碼
	 * @return 批次事件；不存在時回傳 null
	 * @throws CoreException `errors.core.event.batchEvent.noowner`：目前使用者不是 owner 或管理者
	 */
	@Override
	public BatchEvent get(Serializable oid) throws CoreException;

	/**
	 * 儲存批次事件。
	 *
	 * @param entity 批次事件
	 * @return 已儲存的批次事件
	 * @throws CoreException `errors.core.event.batchEvent.noowner`：目前使用者不是 owner 或管理者
	 */
	@Override
	public BatchEvent save(BatchEvent entity) throws CoreException;

	/**
	 * 刪除批次事件及其明細。
	 *
	 * @param entity 批次事件
	 * @throws CoreException `errors.core.event.batchEvent.noowner`：目前使用者不是 owner 或管理者
	 */
	@Override
	public void delete(BatchEvent entity) throws CoreException;

	/**
	 * remoteBatchJob 呼叫此 method，將 detail 加入 queue 中。
	 *
	 * @param batchId 批次事件識別碼
	 * @return 加入的工作數量
	 * @throws cc.macloud.core.common.exception.CoreException
	 *             `errors.core.event.batchEvent.invalidStatus`：批次狀態不允許加入排程
	 */
	public int addBatch(String batchId);

	/**
	 * multi-thread 呼叫此 method 執行 job
	 *
	 * @param jobDetail 批次明細
	 * @throws cc.macloud.core.common.exception.CoreException 執行服務型態不正確或資料存取失敗
	 */
	public void executeJob(BatchDetail jobDetail);

	/**
	 * 排程檢核 detail 是否執行完畢（fail=false）, <br/>
	 * 系統啟動時，將已經進入 Queue 的批次檢核設定為系統錯誤（fail=true）
	 *
	 * @param eventOid 批次事件識別碼
	 * @param isFail 是否將未完成明細標記為失敗
	 * @throws cc.macloud.core.common.exception.CoreException 批次資料無法更新
	 */
	public void updateBatchEvent(String eventOid, boolean isFail);

	/**
	 * 由 batchId 取得所有的 job details
	 *
	 * @param batchId
	 * @return
	 */
	public List<BatchDetail> getDetails(String batchId);

	/**
	 * 批次存 details
	 *
	 * @param details
	 */
	public void saveOrUpdateDetails(Collection<BatchDetail> details);

	/**
	 * 批次刪除傳入 details
	 *
	 * @param details
	 *           預定刪除物件
	 */
	public void deleteDetails(Collection<BatchDetail> details);
}
