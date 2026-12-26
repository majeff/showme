<%@ page import="cc.macloud.core.account.utils.AdminHelper" %><%@ taglib uri='jakarta.tags.core' prefix="c" %><%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %><%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %><%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %><%@ taglib prefix="utils" uri="/WEB-INF/tld/showmoney.tld" %><%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<div class="contenttable">
	<form:form method="post" commandName="content">
		<form:hidden path="uuid"/>
		<table>
			<thead>
				<tr>
					<th width="20%"><spring:message code="msg.contenttemplate.description" /></th>
					<td width="80%"><c:out value="${template.description}" escapeXml="true" /></td>
				</tr>
				<tr>
					<td colspan="2"><input type="button" value="<spring:message code="msg.common.save"/>"
						data-template-code="<c:out value='${templateCode}' escapeXml='true' />" data-content-uuid="<c:out value='${content.uuid}' escapeXml='true' />"
						onclick="if(validateContent(this.form)){this.form.action='/cms/content/content/save/'+encodeURIComponent(this.getAttribute('data-template-code'))+'/'+encodeURIComponent(this.getAttribute('data-content-uuid'))+'.do';this.form.submit();}"><input
						type="button" value="<spring:message code="msg.common.delete"/>"
						data-template-code="<c:out value='${templateCode}' escapeXml='true' />" data-content-uuid="<c:out value='${content.uuid}' escapeXml='true' />"
						onclick="this.form.action='/cms/content/content/delete/'+encodeURIComponent(this.getAttribute('data-template-code'))+'/'+encodeURIComponent(this.getAttribute('data-content-uuid'))+'.do';if(confirm('<spring:message code="msg.common.confirmDelete"/>')) {this.form.submit();}">
						<input type="button" value="<spring:message code="msg.common.cancel" />"
						data-template-code="<c:out value='${templateCode}' escapeXml='true' />"
						onclick="document.location='/cms/content/content/list/'+encodeURIComponent(this.getAttribute('data-template-code'))+'.do'"> <form:errors path="*"
							cssClass="errorBox" /></td>
				</tr>
			</thead>
			<tfoot>
				<tr>
					<td colspan="2"><input type="button" value="<spring:message code="msg.common.save"/>"
						data-template-code="<c:out value='${templateCode}' escapeXml='true' />" data-content-uuid="<c:out value='${content.uuid}' escapeXml='true' />"
						onclick="if(validateContent(this.form)){this.form.action='/cms/content/content/save/'+encodeURIComponent(this.getAttribute('data-template-code'))+'/'+encodeURIComponent(this.getAttribute('data-content-uuid'))+'.do';this.form.submit();}"><input
						type="button" value="<spring:message code="msg.common.delete"/>"
						data-template-code="<c:out value='${templateCode}' escapeXml='true' />" data-content-uuid="<c:out value='${content.uuid}' escapeXml='true' />"
						onclick="this.form.action='/cms/content/content/delete/'+encodeURIComponent(this.getAttribute('data-template-code'))+'/'+encodeURIComponent(this.getAttribute('data-content-uuid'))+'.do';if(confirm('<spring:message code="msg.common.confirmDelete"/>')) {this.form.submit();}">
						<input type="button" value="<spring:message code="msg.common.cancel" />"
						data-template-code="<c:out value='${templateCode}' escapeXml='true' />"
						onclick="document.location='/cms/content/content/list/'+encodeURIComponent(this.getAttribute('data-template-code'))+'.do'"> <form:errors path="*"
							cssClass="errorBox" /></td>
				</tr>
			</tfoot>
			<tbody>
				<tr>
					<th><spring:message code="msg.content.title" /></th>
					<td><form:input path="title" size="30" /></td>
				</tr>
				<tr>
					<th><spring:message code="msg.content.status" /></th>
					<td><c:out value="${nodes[content.status].description}" escapeXml="true" /></td>
				</tr>
				<tr>
					<th><spring:message code="msg.common.sortOrder" /></th>
					<td><form:radiobutton path="sortOrder" value="500" />一般 <form:radiobutton path="sortOrder" value="300" />排後
						<form:radiobutton path="sortOrder" value="700" />排前</td>
				</tr>
				<tr>
					<th><spring:message code="msn.content.publishDate" /></th>
					<td><input type="text" name="startDate"
						value="<fmt:formatDate pattern="yyyy-MM-dd" value="${content.startDate}"/>" class="jqDatePicker"> ~ <input
						type="text" name="endDate" value="<fmt:formatDate pattern="yyyy-MM-dd" value="${content.endDate}"/>"
						class="jqDatePicker"></td>
				</tr>
				<tr>
					<th><spring:message code="msg.common.createDate" /> / <spring:message code="msg.common.createUser" /></th>
					<td><fmt:formatDate pattern="yyyy-MM-dd HH:mm" value="${content.createDate}" /> / <c:out value="${content.createUser}" escapeXml="true" /></td>
				</tr>
				<tr>
					<th><spring:message code="msg.common.modifyDate" /> / <spring:message code="msg.common.modifyUser" /></th>
					<td><fmt:formatDate pattern="yyyy-MM-dd HH:mm" value="${content.modifyDate}" /> / <c:out value="${content.modifyUser}" escapeXml="true" /></td>
				</tr>
				<c:forEach items="${template.elements}" var="element">
					<tr>
						<th><c:out value="${element.name}" escapeXml="true" /></th>
						<td><form:hidden path="elements[${element.code}].type"/><c:choose>
								<c:when test="${'TEXTAREA' eq element.type}">
									<form:textarea path="elements[${element.code}].clob" cols="80" rows="5"/>
								</c:when>
								<c:when test="${'RICH' eq element.type}">
									<form:textarea path="elements[${element.code}].clob" cols="80" rows="5" cssClass="jqRichEditor"/>
								</c:when>
								<c:when test="${'DATE' eq element.type}">
									<input type="text" name="elements[<c:out value='${element.code}' escapeXml='true' />].text" value="<c:out value='${content.elements[element.code].text}' escapeXml='true' />" class="jqDatePicker">
								</c:when>
								<c:when test="${'TIME' eq element.type}">
									<input type="text" name="elements[<c:out value='${element.code}' escapeXml='true' />].text" value="<c:out value='${content.elements[element.code].text}' escapeXml='true' />" class="jqTimePicker">
								</c:when>
								<c:when test="${'TIMESTAMP' eq element.type}">
									<input type="text" name="elements[<c:out value='${element.code}' escapeXml='true' />].text" value="<c:out value='${content.elements[element.code].text}' escapeXml='true' />" class="jqDateTimePicker">
								</c:when>
								<c:when test="${'CHECKBOX' eq element.type}">
									<form:checkboxes path="elements[${element.code}].values" items="${element.labelValueMap}"/>
								</c:when>
								<c:when test="${'RADIO' eq element.type}">
									<form:radiobuttons path="elements[${element.code}].text" items="${element.labelValueMap}"/>
								</c:when>
								<c:when test="${'MENU' eq element.type}">
									<form:select path="elements[${element.code}].text" items="${element.labelValueMap}" multiple="false"></form:select>
								</c:when>
								<c:when test="${'MULTIMENU' eq element.type}">
									<form:select path="elements[${element.code}].values" items="${element.labelValueMap}" multiple="true"></form:select>
								</c:when>
								<c:when test="${('FILE' eq element.type) or ('IMAGE' eq element.type)}">
									<input type="file" name="elements[<c:out value='${element.code}' escapeXml='true' />].text">
								</c:when>
								<c:when test="${'NUMBER' eq element.type}">
									<input type="text" name="elements[<c:out value='${element.code}' escapeXml='true' />].number" value="<c:out value='${content.elements[element.code].text}' escapeXml='true' />">
								</c:when>
								<c:otherwise>
									<input type="text" name="elements[<c:out value='${element.code}' escapeXml='true' />].text" value="<c:out value='${content.elements[element.code].value}' escapeXml='true' />">
								</c:otherwise>
							</c:choose></td>
					</tr>
				</c:forEach>
			</tbody>
		</table>
	</form:form>
</div>
