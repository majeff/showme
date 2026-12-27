<%@ page import="cc.macloud.core.account.utils.AdminHelper" %><%@ taglib uri='jakarta.tags.core' prefix="c" %><%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %><%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %><%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %><%@ taglib prefix="utils" uri="/WEB-INF/tld/showme.tld" %><%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<div class="contenttable">
	<form:form method="post">
		<input type="hidden" name="publishCommand">
		<input type="hidden" name="actionCode">
		<table>
			<thead>
				<tr>
					<th width="20%"><spring:message code="msg.cms.content.contentTemplate.description" /></th>
					<td width="80%"><c:out value="${template.description}" escapeXml="true" /></td>
				</tr>
				<tr>
					<td colspan="2"><input type="button" value="<spring:message code="msg.core.common.action.edit"/>"
						data-template-code="<c:out value='${templateCode}' escapeXml='true' />" data-content-uuid="<c:out value='${content.uuid}' escapeXml='true' />"
						onclick="document.location='/cms/content/content/edit/'+encodeURIComponent(this.getAttribute('data-template-code'))+'/'+encodeURIComponent(this.getAttribute('data-content-uuid'))+'.do'"> <c:forEach
							items="${nodes}" var="node">
							<c:if test="${node.value.status eq content.status}">
								<c:forEach items="${node.value.actions}" var="action">
									<input type="button" name="doFlow" value="<c:out value='${action.description}' escapeXml='true' />"
										data-action-code="<c:out value='${action.code}' escapeXml='true' />" data-template-code="<c:out value='${templateCode}' escapeXml='true' />" data-content-uuid="<c:out value='${content.uuid}' escapeXml='true' />"
										onclick="this.form.actionCode.value=this.getAttribute('data-action-code');this.form.action='/cms/content/content/publish/'+encodeURIComponent(this.getAttribute('data-template-code'))+'/'+encodeURIComponent(this.getAttribute('data-content-uuid'))+'.do';this.form.submit();">
								</c:forEach>
							</c:if>
						</c:forEach> <input type="button" value="<spring:message code="msg.core.common.action.delete"/>"
						data-template-code="<c:out value='${templateCode}' escapeXml='true' />" data-content-uuid="<c:out value='${content.uuid}' escapeXml='true' />"
						onclick="this.form.action='/cms/content/content/delete/'+encodeURIComponent(this.getAttribute('data-template-code'))+'/'+encodeURIComponent(this.getAttribute('data-content-uuid'))+'.do';if(confirm('<spring:message code="msg.core.common.action.confirmDelete"/>')) {this.form.submit();}"><input
						type="button" value="<spring:message code="msg.core.common.system.home" />"
						data-template-code="<c:out value='${templateCode}' escapeXml='true' />"
						onclick="document.location='/cms/content/content/list/'+encodeURIComponent(this.getAttribute('data-template-code'))+'.do'"> <form:errors path="*"
							cssClass="errorBox" /></td>
				</tr>
			</thead>
			<tfoot>
				<tr>
					<td colspan="2"><input type="button" value="<spring:message code="msg.core.common.action.edit"/>"
						data-template-code="<c:out value='${templateCode}' escapeXml='true' />" data-content-uuid="<c:out value='${content.uuid}' escapeXml='true' />"
						onclick="document.location='/cms/content/content/edit/'+encodeURIComponent(this.getAttribute('data-template-code'))+'/'+encodeURIComponent(this.getAttribute('data-content-uuid'))+'.do'"> <c:forEach
							items="${nodes}" var="node">
							<c:if test="${node.value.status eq content.status}">
								<c:forEach items="${node.value.actions}" var="action">
									<input type="button" name="doFlow" value="<c:out value='${action.description}' escapeXml='true' />"
										data-action-code="<c:out value='${action.code}' escapeXml='true' />" data-template-code="<c:out value='${templateCode}' escapeXml='true' />" data-content-uuid="<c:out value='${content.uuid}' escapeXml='true' />"
										onclick="this.form.actionCode.value=this.getAttribute('data-action-code');this.form.action='/cms/content/content/publish/'+encodeURIComponent(this.getAttribute('data-template-code'))+'/'+encodeURIComponent(this.getAttribute('data-content-uuid'))+'.do';this.form.submit();">
								</c:forEach>
							</c:if>
						</c:forEach> <input type="button" value="<spring:message code="msg.core.common.action.delete"/>"
						data-template-code="<c:out value='${templateCode}' escapeXml='true' />" data-content-uuid="<c:out value='${content.uuid}' escapeXml='true' />"
						onclick="this.form.action='/cms/content/content/delete/'+encodeURIComponent(this.getAttribute('data-template-code'))+'/'+encodeURIComponent(this.getAttribute('data-content-uuid'))+'.do';if(confirm('<spring:message code="msg.core.common.action.confirmDelete"/>')) {this.form.submit();}"><input
						type="button" value="<spring:message code="msg.core.common.system.home" />"
						data-template-code="<c:out value='${templateCode}' escapeXml='true' />"
						onclick="document.location='/cms/content/content/list/'+encodeURIComponent(this.getAttribute('data-template-code'))+'.do'"> <form:errors path="*"
							cssClass="errorBox" /></td>
				</tr>
			</tfoot>
			<tbody>
				<tr>
					<th><spring:message code="msg.cms.content.content.title" /></th>
					<td><c:out value="${content.title}" escapeXml="true" /></td>
				</tr>
				<tr>
					<th><spring:message code="msg.cms.content.content.status" /></th>
					<td><c:if test="${!empty content.parentUuid}">
							<spring:message code="msg.cms.content.content.status.publish" />/</c:if> <c:choose>
							<c:when test="${content.status eq '0'}">
								<spring:message code="msg.cms.content.content.status.edit" />
							</c:when>
							<c:when test="${content.status eq '9'}">
								<spring:message code="msg.cms.content.content.status.publish" />
							</c:when>
							<c:otherwise><c:out value="${nodes[content.status].description}" escapeXml="true" /></c:otherwise>
						</c:choose></td>
				</tr>
				<tr>
					<th><spring:message code="msg.cms.content.content.publishDate" /></th>
					<td><fmt:formatDate pattern="yyyy-MM-dd" value="${content.startDate}" /> ~ <fmt:formatDate
							pattern="yyyy-MM-dd" value="${content.endDate}" /></td>
				</tr>
				<tr>
					<th><spring:message code="msg.core.common.field.createDate" /> / <spring:message code="msg.core.common.field.createUser" /></th>
					<td><fmt:formatDate pattern="yyyy-MM-dd HH:mm" value="${content.createDate}" /> / <c:out value="${content.createUser}" escapeXml="true" /></td>
				</tr>
				<tr>
					<th><spring:message code="msg.core.common.field.modifyDate" /> / <spring:message code="msg.core.common.field.modifyUser" /></th>
					<td><fmt:formatDate pattern="yyyy-MM-dd HH:mm" value="${content.modifyDate}" /> / <c:out value="${content.modifyUser}" escapeXml="true" /></td>
				</tr>
				<c:forEach items="${template.elements}" var="element">
					<tr>
						<th><c:out value="${element.name}" escapeXml="true" /></th>
						<td><c:out value="${content.elements[element.code].value}" escapeXml="true" /></td>
					</tr>
				</c:forEach>
			</tbody>
		</table>
	</form:form>
</div>
