/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cms.WebContent.js.cookie
   Module Description   : CMS 選單偏好 Cookie 存取工具
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++ */

/**
 * 提供最小化的 Cookie 讀寫功能，避免依賴未維護的 jQuery Cookie 外掛。
 */
var CmsCookie = {
	get: function (name) {
		var prefix = encodeURIComponent(name) + '=';
		var cookies = document.cookie ? document.cookie.split(';') : [];
		for (var i = 0; i < cookies.length; i++) {
			var cookie = cookies[i].replace(/^\s+/, '');
			if (cookie.indexOf(prefix) === 0) {
				return decodeURIComponent(cookie.substring(prefix.length));
			}
		}
		return undefined;
	},
	set: function (name, value) {
		var attributes = ['path=/', 'SameSite=Lax'];
		if (window.location.protocol === 'https:') {
			attributes.push('Secure');
		}
		document.cookie = encodeURIComponent(name) + '=' + encodeURIComponent(value) + '; ' + attributes.join('; ');
	}
};
