/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.workflow.service.WorkflowService
   Module Description   : CMS 工作流程：服務介面
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.workflow.service;

import java.util.Map;

import cc.macloud.cms.workflow.entity.FlowNode;
import cc.macloud.cms.workflow.entity.Workflow;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.DomainService;

/**
 * @author jeffma
 *
 */
public interface WorkflowService extends DomainService<Workflow> {

	public static final String PUBLISH_DIRECT = "PUBLISH_DIRECT";
	public FlowNode getNode(String nodeUuid) throws CoreException;

	public Map<String, FlowNode> getNodes(String workflowCode) throws CoreException;

	/**
	 * 儲存流程節點。
	 *
	 * @param flowNode 流程節點
	 * @return 已儲存的節點
	 * @throws CoreException `errors.cms.workflow.flowNode.workflowRequired`：節點未指定工作流程
	 */
	public FlowNode saveNode(FlowNode flowNode) throws CoreException;

}
