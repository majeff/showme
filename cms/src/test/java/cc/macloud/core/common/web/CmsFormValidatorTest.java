package cc.macloud.core.common.web;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Date;

import org.junit.Test;
import org.springframework.validation.BeanPropertyBindingResult;

import cc.macloud.cms.content.entity.Content;
import cc.macloud.core.account.entity.User;

/**
 * 驗證原 Commons Validator 規則已由 Spring Validator 承接。
 */
public class CmsFormValidatorTest {

	private final CmsFormValidator validator = new CmsFormValidator();

	@Test
	public void testUserRequiredFields() {
		User user = new User();
		BeanPropertyBindingResult errors = new BeanPropertyBindingResult(user, "user");

		validator.validate(user, errors);

		assertEquals(4, errors.getErrorCount());
		assertTrue(errors.getFieldError("loginId") != null);
		assertTrue(errors.getFieldError("nameNative") != null);
		assertTrue(errors.getFieldError("credentialsExpireDate") != null);
		assertTrue(errors.getFieldError("accountExpireDate") != null);
	}

	@Test
	public void testValidUser() {
		User user = new User("user");
		user.setNameNative("測試使用者");
		user.setCredentialsExpireDate(new Date());
		user.setAccountExpireDate(new Date());
		BeanPropertyBindingResult errors = new BeanPropertyBindingResult(user, "user");

		validator.validate(user, errors);

		assertEquals(0, errors.getErrorCount());
	}

	@Test
	public void testContentTitleIsRequired() {
		Content content = new Content();
		BeanPropertyBindingResult errors = new BeanPropertyBindingResult(content, "content");

		validator.validate(content, errors);

		assertEquals("title", errors.getFieldError().getField());
		assertEquals("errors.core.common.validation.required", errors.getFieldError().getCode());
	}
}
