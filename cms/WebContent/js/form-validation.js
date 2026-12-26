/* 共用表單驗證；伺服端驗證仍為最終驗證。 */
(function (global) {
    "use strict";

    function required(form, name, label) {
        var field = form.elements[name];
        if (field && String(field.value || "").trim().length > 0) {
            return true;
        }
        global.alert(label + " 為必要欄位");
        if (field && field.focus) {
            field.focus();
        }
        return false;
    }

    global.validateUser = function (form) {
        return required(form, "loginId", "帳號")
            && required(form, "nameNative", "中文名稱")
            && required(form, "credentialsExpireDate", "密碼過期日")
            && required(form, "accountExpireDate", "帳號到期日");
    };

    global.validateContent = function (form) {
        return required(form, "title", "標題");
    };
}(window));
