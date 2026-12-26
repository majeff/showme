package cc.macloud.core.common.web;

import org.springframework.validation.Errors;
import org.springframework.validation.ValidationUtils;
import org.springframework.validation.Validator;

import cc.macloud.cms.content.entity.Content;
import cc.macloud.core.account.entity.User;

/**
 * CMS 表單驗證，取代 Spring Modules Commons Validator。
 */
public class CmsFormValidator implements Validator {

	@Override
	public boolean supports(Class<?> clazz) {
		return User.class.isAssignableFrom(clazz) || Content.class.isAssignableFrom(clazz);
	}

	@Override
	public void validate(Object target, Errors errors) {
		if (target instanceof User) {
			validateUser(errors);
		} else if (target instanceof Content) {
			ValidationUtils.rejectIfEmptyOrWhitespace(errors, "title", "errors.required",
					new Object[] { "msg.content.title" });
		}
	}

	private void validateUser(Errors errors) {
		ValidationUtils.rejectIfEmptyOrWhitespace(errors, "loginId", "errors.required",
				new Object[] { "msg.account.user.loginId" });
		ValidationUtils.rejectIfEmptyOrWhitespace(errors, "nameNative", "errors.required",
				new Object[] { "msg.account.user.nameNative" });
		ValidationUtils.rejectIfEmptyOrWhitespace(errors, "credentialsExpireDate", "errors.required",
				new Object[] { "msg.account.user.credentialsExpireDate" });
		ValidationUtils.rejectIfEmptyOrWhitespace(errors, "accountExpireDate", "errors.required",
				new Object[] { "msg.account.user.accountExpireDate" });
	}
}
