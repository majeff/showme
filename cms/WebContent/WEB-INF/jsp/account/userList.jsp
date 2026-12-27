<%@ page import="cc.macloud.core.account.utils.AdminHelper" %><%@ taglib uri='jakarta.tags.core' prefix="c" %><%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %><%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %><%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %><%@ taglib prefix="utils" uri="/WEB-INF/tld/showme.tld" %><%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<div class="contenttable">
	<table>
		<caption class="querytable">
			<form:form action="/cms/account/user/search.do" method="post" modelAttribute="qryForm">
				<table>
					<tr>
						<th><spring:message code="msg.core.account.user.loginId" />
						</th>
						<td><input type="text" name="loginId" value="<c:out value='${loginId}' escapeXml='true' />"></td>
						<th><spring:message code="msg.core.account.user.group" />
						</th>
						<td><input type="text" name="groupCode" value="<c:out value='${groupCode}' escapeXml='true' />"></td>
					</tr>
					<tr>
						<th><spring:message code="msg.core.account.user.nameNative" />
						</th>
						<td><input type="text" name="nameNative" value="<c:out value='${nameNative}' escapeXml='true' />"></td>
						<th><spring:message code="msg.core.account.user.isActive" />
						</th>
						<td><input type="radio" name="isActive" value="" checked="checked">不限<input type="radio" name="isActive" value="true">啟用
							<input type="radio" name="isActive" value="false">停用</td>
					</tr>
					<tfoot>
						<tr>
							<td colspan="5"><input type="submit" value="<spring:message code="msg.core.common.action.search" />"> <input
								type="button" value="<spring:message code="msg.core.common.action.create" />"
								onclick="document.location='/cms/account/user/create.do'"> <spring:hasBindErrors name="" /> <form:errors
									path="*" cssClass="errorBox" />
						</tr>
						</td>
					</tfoot>
				</table>
			</form:form>
		</caption>
		<thead>
			<tr>
				<th scope="col"><spring:message code="msg.core.account.user.loginId" /></th>
				<th scope="col"><spring:message code="msg.core.account.user.nameNative" /></th>
				<th scope="col"><spring:message code="msg.core.account.user.group" /></th>
				<th scope="col"><spring:message code="msg.core.account.user.accountNonLocked" /></th>
				<th scope="col"><spring:message code="msg.core.account.user.credentialsExpireDate" /></th>
			</tr>
		</thead>
		<tfoot>
			<tr>
				<td colspan="5"><utils:pageutil pagerObj="${pager}" link="/cms/account/user/search.do" /></td>
			</tr>
		</tfoot>
		<tbody>
			<c:forEach items="${objs}" var="user" varStatus="index">
				<tr <c:if test="${index.count%2==0}"> class="odd"</c:if>>
					<th scope="row" id="r${index.count}"><a href="/cms/account/user/view/<c:out value='${user.loginId}' escapeXml='true' />.do"><c:out value="${user.loginId}" escapeXml="true" /></a></th>
					<td><c:out value="${user.nameNative}" escapeXml="true" /></td>
					<td><c:out value="${user.group.description}" escapeXml="true" /> / <c:out value="${user.groupCode}" escapeXml="true" /></td>
					<td><c:out value="${user.accountNonLocked}" escapeXml="true" /></td>
					<td><fmt:formatDate pattern="yyyy-MM-dd" value="${user.credentialsExpireDate}" /></td>
				</tr>
			</c:forEach>
		</tbody>
	</table>
</div>
