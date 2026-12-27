<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %><%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %><%@ taglib uri="jakarta.tags.core" prefix="c" %><%@ taglib prefix="showmoney" uri="/WEB-INF/tld/showmoney.tld" %>
<title><spring:message code="msg.system.common.title" text="管理介面" /></title>
<link href="/css/style.css" rel="stylesheet" type="text/css" />
<link href="/css/table.css" rel="stylesheet" type="text/css" />
<script type="text/javascript" src="/js/jquery-4.1.0.min.js"></script>
<script type="text/javascript" src="/js/tinymce-8.12.0/tinymce.min.js"></script>
<script type="text/javascript" src="/js/cookie.js"></script>
<script type="text/javascript" src="/js/common.js"></script>
<c:if test="${!empty validatorName}">
<script type="text/javascript" src="/js/form-validation.js"></script></c:if>
<c:if test="${!empty moduleJS}">
<script type="text/javascript" src="/js/<c:out value='${moduleJS}' escapeXml='true' />"></script></c:if>
<script type="text/javascript">
	$(document).ready(function() {
	  if (CmsCookie.get('menu.hidden') == 'true' && $("#LeftBox").css('display') == 'block') {
		  $("#LeftBox").hide();
		  $("#RightBox").css('marginLeft', '0');
		  $("#Mobile").css('background', 'url(/images/center.gif)');
	  }
	  if ($("#mainFunc").html() == '') {
		  $("#mainFunc").html(CmsCookie.get('menu.mainFunc'));
	  }
	  if ($("#secFunc").html() == '') {
		  $("#secFunc").html(CmsCookie.get('menu.secFunc'));
	  }
	  tinymce.init({
	    selector : '.jqRichEditor',
	    license_key : 'gpl',
	    base_url : '/js/tinymce-8.12.0',
	    skin : 'oxide',
	    content_css : '/js/tinymce-8.12.0/skins/content/default/content.min.css',
	    plugins : 'advlist autolink code image link lists table',
	    toolbar : 'undo redo | blocks | bold italic underline | alignleft aligncenter alignright | bullist numlist | link image table | code',
	    promotion : false,
	    branding : false,
	    menubar : 'file edit view insert format tools table help'
	  });
  });
</script>