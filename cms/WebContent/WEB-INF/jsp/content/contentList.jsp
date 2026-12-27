<%@ page import="cc.macloud.core.account.utils.AdminHelper" %><%@ taglib uri='jakarta.tags.core' prefix="c" %><%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %><%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %><%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %><%@ taglib prefix="utils" uri="/WEB-INF/tld/showme.tld" %><%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<div class="contenttable">
	<table>
		<caption class="querytable">
			<form:form method="post" modelAttribute="qryForm">
				<table>
					<tr>
						<th><spring:message code="msg.cms.content.content.startDate" />
						</td>
						<td>
						<input type="date" name="startDate" value="<fmt:formatDate pattern="yyyy-MM-dd" value="${qryForm.startDate}" />">
						</td>
						<th><spring:message code="msg.cms.content.content.endDate" />
						</td>
						<td><input type="date" name="endDate" value="<fmt:formatDate pattern="yyyy-MM-dd" value="${qryForm.endDate}" />"></td>
					</tr>
					<tr>
						<th><spring:message code="msg.cms.content.content.status" />
						</td>
						<td><input type="radio" name="isActive" value=""><spring:message code="msg.core.common.option.all" /><input type="radio" name="isActive" value="true"><spring:message code="msg.cms.content.content.status.publish" /><input type="radio" name="isActive" value="false"><spring:message code="msg.cms.content.content.status.edit" /></td>
						<th><spring:message code="msg.cms.content.content.title" />
						</td>
						<td><input type="text" name="title" value="<c:out value='${qryForm.title}' escapeXml='true' />"></td>
					</tr>
					<tfoot>
						<tr>
							<td colspan="5"><input type="button" value="<spring:message code="msg.core.common.action.search"/>"
								data-template-code="<c:out value='${templateCode}' escapeXml='true' />"
								onclick="this.form.action='/cms/content/content/search/'+encodeURIComponent(this.getAttribute('data-template-code'))+'.do';this.form.submit();"> <input
								type="button" value="<spring:message code="msg.core.common.action.create" />"
								data-template-code="<c:out value='${templateCode}' escapeXml='true' />"
								onclick="document.location='/cms/content/content/create/'+encodeURIComponent(this.getAttribute('data-template-code'))+'.do'">
								<form:errors path="*" cssClass="errorBox" />
						</tr>
						</td>
					</tfoot>
				</table>
			</form:form>
		</caption>
		<thead>
			<tr>
				<th scope="col" width="10%"><spring:message code="msg.cms.content.content.publishDate" /></th>
				<th scope="col" width="20%"><spring:message code="msg.cms.content.content.subject" /></th>
				<th scope="col" width="10%"><spring:message code="msg.cms.content.content.status" /></th>
				<th scope="col" width="10%"><spring:message code="msg.core.common.field.modifyUser" /></th>
				<th scope="col" width="10%"><spring:message code="msg.core.common.field.modifyDate" /></th>
				<th scope="col" width="10%"><spring:message code="msg.core.common.field.createUser" /></th>
				<th scope="col" width="10%"><spring:message code="msg.core.common.field.createDate" /></th>
				<th scope="col" width="20%"> </th>
			</tr>
		</thead>
		<tfoot>
			<tr>
				<td colspan="5"><utils:pageutil pagerObj="${pager}" link="/cms/content/content/search/${templateCode}.do" /></td>
			</tr>
		</tfoot>
		<tbody>
			<c:forEach items="${objs}" var="content" varStatus="index">
				<tr <c:if test="${index.count%2==0}"> class="odd"</c:if>>
					<td id="r${index.count}"><fmt:formatDate pattern="yyyy-MM-dd" value="${content.startDate}" /></td>
					<td><a href="/cms/content/content/view/<c:out value='${templateCode}' escapeXml='true' />/<c:out value='${content.uuid}' escapeXml='true' />.do"><c:out value="${content.title}" escapeXml="true" /></a></td>
					<td><c:if test="${!empty content.parentUuid}"><spring:message code="msg.cms.content.content.status.publish" />/</c:if><c:choose><c:when test="${content.status eq '0'}"><spring:message code="msg.cms.content.content.status.edit" /></c:when><c:when test="${content.status eq '9'}"><spring:message code="msg.cms.content.content.status.publish" /></c:when>
					<c:otherwise><c:out value="${nodes[content.status].description}" escapeXml="true" /></c:otherwise> </c:choose></td>
					<td><c:out value="${content.modifyUser}" escapeXml="true" /></td>
					<td><fmt:formatDate pattern="yyyy-MM-dd" value="${content.modifyDate}" /></td>
					<td><c:out value="${content.createUser}" escapeXml="true" /></td>
					<td><fmt:formatDate pattern="yyyy-MM-dd" value="${content.createDate}" /></td>
					<td> </td>
				</tr>
			</c:forEach>
		</tbody>
	</table>
</div>
