<%@ page import="cc.macloud.core.account.utils.AdminHelper" %><%@ taglib uri='jakarta.tags.core' prefix="c" %><%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %><%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %><%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %><%@ taglib prefix="utils" uri="/WEB-INF/tld/showme.tld" %><%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<div class="contenttable">
	<table>
		<thead>
			<tr>
				<th scope="col" width="10%"><spring:message code="msg.cms.content.content.publishDate" /></th>
				<th scope="col" width="20%"><spring:message code="msg.cms.content.content.subject" /></th>
				<th scope="col" width="70%"><spring:message code="msg.cms.content.content.body" /></th>
			</tr>
		</thead>
		<tbody>
			<c:forEach items="${contents}" var="content" varStatus="index">
				<tr <c:if test="${index.count%2==0}"> class="odd"</c:if>>
					<td id="r${index.count}"><fmt:formatDate pattern="yyyy-MM-dd" value="${content.startDate}" /></td>
					<td><c:out value="${content.title}" escapeXml="true" /></td>
					<td>${safeBodies[index.index]}</td>
				</tr>
			</c:forEach>
		</tbody>
	</table>
</div>
