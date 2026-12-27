/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.core.web.AccountMailTemplateTest
   Module Description   : 帳號郵件樣板整合測試
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.core.web;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.BeforeClass;
import org.junit.Test;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import cc.macloud.core.account.entity.Group;
import cc.macloud.core.account.entity.User;
import cc.macloud.core.account.service.GroupService;
import cc.macloud.core.account.service.UserService;
import cc.macloud.core.common.service.TemplateService;
import cc.macloud.core.message.entity.Mail;
import cc.macloud.core.message.service.MailService;

/** 透過 Spring IoC、H2 與 CMS classpath 驗證帳號郵件樣板。 */
public class AccountMailTemplateTest {
	private static ClassPathXmlApplicationContext context;
	private static TemplateService templates;
	private static UserService userService;
	private static GroupService groupService;
	private static MailService mailService;

	@BeforeClass
	public static void setUpBeforeClass() {
		context = new ClassPathXmlApplicationContext(new String[] { "classpath*:conf/applicationContext.xml",
				"classpath*:conf/applicationContext-*.xml" });
		templates = context.getBean("templateService", TemplateService.class);
		userService = context.getBean(UserService.class);
		groupService = context.getBean(GroupService.class);
		mailService = context.getBean(MailService.class);
	}

	@Test
	public void formatsResetPasswordMail() throws Exception {
		User user = user();
		Mail mail = templates.formatToMail("account/User.resetPassword",
				Map.of("userObj", user, "newPassword", "new<&password"));

		assertEquals("密碼重設通知", mail.getSubject());
		assertEquals(Mail.MIME_TYPE_HTML_UTF8, mail.getMimeType());
		assertTrue(mail.getBody().contains("重設"));
		assertTrue(mail.getBody().contains("jeff&lt;admin"));
		assertTrue(mail.getBody().contains("new&lt;&amp;password"));
	}

	@Test
	public void formatsCreateUserMail() throws Exception {
		Mail mail = templates.formatToMail("account/User.create",
				Map.of("userObj", user(), "password", "initial<&password"));

		assertEquals("新帳號通知", mail.getSubject());
		assertEquals(Mail.MIME_TYPE_HTML_UTF8, mail.getMimeType());
		assertTrue(mail.getBody().contains("initial&lt;&amp;password"));
	}

	@Test
	public void userServicePersistsMailFromCmsTemplateThroughH2() throws Exception {
		String suffix = String.valueOf(System.nanoTime());
		String groupCode = "MAIL-" + suffix;
		String loginId = "mail-user-" + suffix;
		Group group = groupService.save(new Group(groupCode, "Mail integration"));
		User user = userService.createUser(new User(loginId), "initial-secret", group.getCode(), false);
		user.setEmail(loginId + "@example.com");
		userService.save(user);
		user = userService.get(loginId);

		userService.resetPassword(user, "reset<&secret", true);
		List<Mail> mails = mailService.getList(0, -1, null, new String[] { "oid desc" });
		Mail saved = mails.stream().filter(mail -> "密碼重設通知".equals(mail.getSubject()))
				.filter(mail -> mail.getBody().contains("reset&lt;&amp;secret"))
				.findFirst().orElseThrow();
		assertEquals(Mail.MIME_TYPE_HTML_UTF8, saved.getMimeType());
		assertTrue(saved.getTo().contains(user.getEmail()));
	}

	private User user() {
		User user = new User("jeff<admin");
		user.setNameNative("Jeff <Admin>");
		return user;
	}
}
