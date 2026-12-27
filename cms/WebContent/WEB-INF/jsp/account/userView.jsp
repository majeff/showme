<%@ page import="cc.macloud.core.account.utils.AdminHelper" %><%@ taglib uri='jakarta.tags.core' prefix="c" %><%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %><%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %><%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %><%@ taglib prefix="utils" uri="/WEB-INF/tld/showme.tld" %><%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<div class="contenttable">
	<form:form method="post" commandName="user">
		<table>
			<thead>
				<tr style="height: 1px">
					<td width="20%"></td>
					<td width="80%"></td>
				</tr>
				<tr>
					<td colspan="2"><input type="button" value="<spring:message code="msg.core.common.action.edit"/>"
						data-login-id="<c:out value='${user.loginId}' escapeXml='true' />"
						onclick="document.location='/cms/account/user/edit/'+encodeURIComponent(this.getAttribute('data-login-id'))+'.do';"><input
						type="button" value="<spring:message code="msg.core.common.action.resetPwd"/>"
						data-login-id="<c:out value='${user.loginId}' escapeXml='true' />"
						onclick="this.form.action='/cms/account/user/resetPwd/'+encodeURIComponent(this.getAttribute('data-login-id'))+'.do';this.form.submit();"> <input
						type="button" value="<spring:message code="msg.core.common.system.home" />"
						onclick="document.location='/cms/account/user/list.do'"> <form:errors path="*" cssClass="errorBox" /></td>
				</tr>
			</thead>
			<tfoot>
				<tr>
					<td colspan="2"><input type="button" value="<spring:message code="msg.core.common.action.edit"/>"
						data-login-id="<c:out value='${user.loginId}' escapeXml='true' />"
						onclick="document.location='/cms/account/user/edit/'+encodeURIComponent(this.getAttribute('data-login-id'))+'.do';"><input
						type="button" value="<spring:message code="msg.core.common.action.resetPwd"/>"
						data-login-id="<c:out value='${user.loginId}' escapeXml='true' />"
						onclick="this.form.action='/cms/account/user/resetPwd/'+encodeURIComponent(this.getAttribute('data-login-id'))+'.do';this.form.submit();"> <input
						type="button" value="<spring:message code="msg.core.common.system.home" />"
						onclick="document.location='/cms/account/user/list.do'"></td>
				</tr>
			</tfoot>
			<tbody>
				<tr>
					<td><spring:message code="msg.core.account.user.loginId" /></td>
					<td><c:out value="${user.loginId}" escapeXml="true" /></td>
				</tr>
				<tr>
					<td><spring:message code="msg.core.account.user.nameNative" /></td>
					<td><c:out value="${user.nameNative}" escapeXml="true" /></td>
				</tr>
				<tr>
					<td><spring:message code="msg.core.account.user.group" /></td>
					<td><c:out value="${user.group.codeDesc}" escapeXml="true" /></td>
				</tr>
				<tr>
					<td><spring:message code="msg.core.account.user.email" /></td>
					<td><c:out value="${user.email}" escapeXml="true" /></td>
				</tr>
				<tr>
					<td><spring:message code="msg.core.account.user.mobile" /></td>
					<td><c:out value="${user.mobile}" escapeXml="true" /></td>
				</tr>
				<tr>
					<td><spring:message code="msg.core.account.user.phone" /></td>
					<td><c:out value="${user.phone}" escapeXml="true" /></td>
				</tr>
				<tr>
					<td><spring:message code="msg.core.account.user.lang" /></td>
					<td><c:out value="${user.lang}" escapeXml="true" /></td>
				</tr>
				<tr>
					<td><spring:message code="msg.core.account.user.accountExpireDate" /> / <spring:message code="msg.core.account.user.accountNonLocked" /></td>
					<td><fmt:formatDate pattern="yyyy-MM-dd HH:mm" value="${user.accountExpireDate}" /> / <c:out value="${user.accountNonLocked}" escapeXml="true" /></td>
				</tr>
				<tr>
					<td><spring:message code="msg.core.account.user.credentialsExpireDate" /> / <spring:message code="msg.core.account.user.needChangePassword" /></td>
					<td><fmt:formatDate pattern="yyyy-MM-dd HH:mm" value="${user.credentialsExpireDate}" /> / <c:out value="${user.needChangePassword}" escapeXml="true" /></td>
				</tr>
			</tbody>
		</table>
	</form:form>
</div>
