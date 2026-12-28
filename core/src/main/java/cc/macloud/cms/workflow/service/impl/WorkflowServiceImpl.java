/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.workflow.service.impl.WorkflowServiceImpl
   Module Description   : CMS 工作流程：服務實作
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.workflow.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import cc.macloud.cms.content.entity.Content;
import cc.macloud.cms.workflow.entity.FlowAction;
import cc.macloud.cms.workflow.entity.FlowNode;
import cc.macloud.cms.workflow.entity.Workflow;
import cc.macloud.cms.workflow.service.WorkflowService;
import cc.macloud.core.common.dao.ObjectDao;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.impl.DomainServiceImpl;
import cc.macloud.core.common.utils.dao.CommonCriteria;

/**
 * @author jeffma
 *
 */
public class WorkflowServiceImpl extends DomainServiceImpl<Workflow>
		implements WorkflowService, InitializingBean {

	private ObjectDao<FlowNode> flowNodeDao;
	private TransactionOperations transactionOperations;

	/**
	 * @param flowNodeDao
	 *           the flowNodeDao to set
	 */
	public void setFlowNodeDao(ObjectDao<FlowNode> flowNodeDao) {
		this.flowNodeDao = flowNodeDao;
	}

	/**
	 * @param transactionOperations 設定初始化使用的交易操作
	 */
	public void setTransactionOperations(TransactionOperations transactionOperations) {
		this.transactionOperations = transactionOperations;
	}

	/**
	 * 初始化預設的直接發佈工作流程。
	 */
	@Override
	public void afterPropertiesSet() throws Exception {
		transactionOperations.executeWithoutResult(status -> {
			if (getDao().get(WorkflowService.PUBLISH_DIRECT) != null) {
				return;
			}
			Workflow workflow = new Workflow(WorkflowService.PUBLISH_DIRECT, Content.Status.PUBLISH.getDesc());
			FlowNode editing = new FlowNode(workflow, Content.Status.EDITING.getDesc(),
					Content.Status.EDITING.getCode());
			workflow.setStartNode(editing);
			workflow = getDao().saveOrUpdate(workflow);
			FlowNode published = flowNodeDao.save(new FlowNode(workflow, Content.Status.PUBLISH.getDesc(),
					Content.Status.PUBLISH.getCode()));
			workflow.getStartNode().addAction(new FlowAction(published, "publish", Content.Status.PUBLISH.getDesc()));
			getDao().saveOrUpdate(workflow);
		});
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.cms.workflow.service.WorkflowService#getNode(java.lang.String)
	 */
	public FlowNode getNode(String nodeUuid) throws CoreException {
		return flowNodeDao.get(nodeUuid);
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.cms.workflow.service.WorkflowService#saveNode(cc.macloud.cms.workflow.entity.FlowNode)
	 */
	@Transactional(readOnly = false)
	public FlowNode saveNode(FlowNode flowNode) throws CoreException {
		if (flowNode.getWorkflow() == null) {
			throw new CoreException("errors.cms.workflow.flowNode.workflowRequired", flowNode.getUuid());
		}
		return flowNodeDao.save(flowNode);
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.common.service.impl.DomainServiceImpl#delete(java.lang.Object)
	 */
	@Override
	@Transactional(readOnly = false)
	public void delete(Workflow entity) throws CoreException {
		CommonCriteria cri = new CommonCriteria();
		cri.addEq("workflow", entity);
		List<FlowNode> nodes = flowNodeDao.getList(cri, null);

		// 先清除 workflow 對節點的階層關聯，避免刪除節點後再 cascade merge 已刪除實體。
		entity = getDao().get(entity.getCode());
		if (entity.getStartNode() != null) {
			entity.setStartNode(null);
			entity = super.save(entity);
			getDao().flush();
		}

		flowNodeDao.deleteBatch(nodes);
		super.delete(entity);
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.cms.workflow.service.WorkflowService#getNodes(java.lang.String)
	 */
	@Override
	public Map<String, FlowNode> getNodes(String workflowCode) throws CoreException {
		CommonCriteria cri = new CommonCriteria();
		cri.addEq("workflow.code", workflowCode);

		return flowNodeDao.getMap("status", cri, null);
	}
}
