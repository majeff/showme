package cc.macloud.cms.workflow.service.impl;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

import cc.macloud.cms.workflow.entity.FlowNode;
import cc.macloud.cms.workflow.entity.Workflow;
import cc.macloud.core.common.dao.ObjectDao;
import cc.macloud.core.common.exception.CoreException;

/** 驗證 workflow service 的 DAO 委派與節點關聯清理契約。 */
public class WorkflowServiceImplTest {
	private WorkflowServiceImpl service;
	private ObjectDao<Workflow> workflowDao;
	private ObjectDao<FlowNode> flowNodeDao;

	@Before
	@SuppressWarnings("unchecked")
	public void setUp() {
		service = new WorkflowServiceImpl();
		workflowDao = mock(ObjectDao.class);
		flowNodeDao = mock(ObjectDao.class);
		service.setDao(workflowDao);
		service.setFlowNodeDao(flowNodeDao);
	}

	@Test
	public void delegatesNodeReadAndSave() throws Exception {
		FlowNode node = mock(FlowNode.class);
		Workflow workflow = mock(Workflow.class);
		when(node.getWorkflow()).thenReturn(workflow);
		when(flowNodeDao.get("node")).thenReturn(node);
		when(flowNodeDao.save(node)).thenReturn(node);

		assertSame(node, service.getNode("node"));
		assertSame(node, service.saveNode(node));
		verify(flowNodeDao).get("node");
		verify(flowNodeDao).save(node);
	}

	@Test
	public void rejectsNodeWithoutWorkflow() throws Exception {
		FlowNode node = mock(FlowNode.class);
		assertThrows(CoreException.class, () -> service.saveNode(node));
		verify(flowNodeDao, never()).save(any());
	}

	@Test
	public void deletesNodesAndClearsStartNode() throws Exception {
		Workflow stale = mock(Workflow.class);
		Workflow managed = mock(Workflow.class);
		FlowNode startNode = mock(FlowNode.class);
		List<FlowNode> nodes = List.of(mock(FlowNode.class));
		when(stale.getCode()).thenReturn("flow");
		when(flowNodeDao.getList(any(), any())).thenReturn(nodes);
		when(workflowDao.get("flow")).thenReturn(managed);
		when(managed.getStartNode()).thenReturn(startNode);
		when(workflowDao.saveOrUpdate(managed)).thenReturn(managed);

		service.delete(stale);

		verify(managed).setStartNode(null);
		verify(workflowDao).flush();
		verify(flowNodeDao).deleteBatch(nodes);
		verify(workflowDao).delete(managed);
	}

	@Test
	public void deletesWithoutStartNodeAndReadsStatusMap() throws Exception {
		Workflow stale = mock(Workflow.class);
		Workflow managed = mock(Workflow.class);
		List<FlowNode> nodes = List.of();
		Map<String, FlowNode> byStatus = Map.of("DRAFT", mock(FlowNode.class));
		when(stale.getCode()).thenReturn("flow");
		when(flowNodeDao.getList(any(), any())).thenReturn(nodes);
		when(workflowDao.get("flow")).thenReturn(managed);
		when(flowNodeDao.getMap(eq("status"), any(), any())).thenReturn(byStatus);

		service.delete(stale);
		assertSame(byStatus, service.getNodes("flow"));
		verify(workflowDao, never()).flush();
		verify(flowNodeDao).deleteBatch(nodes);
		verify(workflowDao).delete(managed);
	}
}
