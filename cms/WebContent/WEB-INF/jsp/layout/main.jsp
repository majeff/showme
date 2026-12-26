<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %><%@ page import="cc.macloud.core.account.utils.AdminHelper" %><%@ taglib uri="jakarta.tags.core" prefix="c" %><%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<jsp:include page="/WEB-INF/jsp/layout/include/main_head.jsp"/>
</head>
<body>
	<div class="header">
		<jsp:include page="/WEB-INF/jsp/layout/include/main_header.jsp"/>
	</div>
	<div class="left" id="LeftBox">
		<jsp:include page="/WEB-INF/jsp/layout/include/main_left.jsp"/>
	</div>
	<div class="rrcc" id="RightBox">
		<div class="center" id="Mobile" onclick="show_menuC()"></div>
		<div class="right">
			<div class="right01">
				<img src="/images/04.gif" /> <span id="mainFunc"><c:out value="${mainFunc}"/></span> &gt; <span id="secFunc"><c:out value="${secFunc}"/></span> &gt;
			</div>
			<div class="right02">
				<jsp:include page="${right}"/>
			</div>
		</div>
	</div>
</body>
</html>
