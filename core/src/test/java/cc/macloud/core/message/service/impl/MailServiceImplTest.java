/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.message.service.impl.MailServiceImplTest
   Module Description   : 測試服務、資料存取與 Web 行為
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.message.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.springframework.mail.javamail.JavaMailSender;

import cc.macloud.core.common.dao.ObjectDao;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.message.entity.Mail;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

/** 驗證郵件服務的訊息組裝、旗標與失敗處理。 */
public class MailServiceImplTest {
	@Rule
	public TemporaryFolder temporaryFolder = new TemporaryFolder();

	private MailServiceImpl service;
	private ObjectDao<Mail> dao;
	private JavaMailSender mailSender;
	private MimeMessage message;

	@Before
	@SuppressWarnings("unchecked")
	public void setUp() {
		service = new MailServiceImpl();
		dao = mock(ObjectDao.class);
		mailSender = mock(JavaMailSender.class);
		message = new MimeMessage(Session.getInstance(new Properties()));
		service.setDao(dao);
		service.setMailSender(mailSender);
		when(mailSender.createMimeMessage()).thenReturn(message);
	}

	@Test
	public void marksAttachmentsWhenSaving() throws Exception {
		Mail mail = new Mail("subject", "body", "to@example.com", null);
		mail.getAttachments().put("a.txt", "a.txt");
		when(dao.saveOrUpdate(mail)).thenReturn(mail);

		service.save(mail);
		assertTrue(mail.isHasAttachment());
		verify(dao).saveOrUpdate(mail);
	}

	@Test
	public void buildsAndSendsMimeMessage() throws Exception {
		service.sendMail("to@example.com,second@example.com", "cc@example.com", "bcc@example.com",
				"測試", "<b>body</b>", null, null, "from@example.com");

		assertEquals(2, message.getRecipients(Message.RecipientType.TO).length);
		assertEquals(1, message.getRecipients(Message.RecipientType.CC).length);
		assertEquals(1, message.getRecipients(Message.RecipientType.BCC).length);
		verify(mailSender).send(message);
	}

	@Test
	public void buildsSemicolonRecipientsReplyAndLocalParts() throws Exception {
		java.io.File inline = temporaryFolder.newFile("inline.txt");
		java.io.File attachment = temporaryFolder.newFile("attachment.txt");
		Map<String, String> inlines = Map.of("inline-id", inline.getAbsolutePath());
		Map<String, String> attachments = Map.of("attachment.txt", attachment.getAbsolutePath());
		service.setReply("reply@example.com");

		service.sendMail("first@example.com;second@example.com", "cc1@example.com;cc2@example.com",
				"bcc1@example.com;bcc2@example.com", "", "body", inlines, attachments, null);

		assertEquals(2, message.getRecipients(Message.RecipientType.TO).length);
		assertEquals(2, message.getRecipients(Message.RecipientType.CC).length);
		assertEquals(2, message.getRecipients(Message.RecipientType.BCC).length);
		assertEquals(1, message.getReplyTo().length);
		assertEquals("", message.getSubject());
		MimeMultipart multipart = (MimeMultipart) message.getContent();
		assertEquals(3, multipart.getCount());
		assertEquals("inline-id", multipart.getBodyPart(0).getHeader(MailServiceImpl.HEADER_CONTENT_ID)[0]);
		verify(mailSender).send(message);
	}

	@Test
	public void buildsUrlPartsFromLocalFileUrlsAndRejectsInvalidUrl() throws Exception {
		java.io.File file = temporaryFolder.newFile("url-part.txt");
		String fileUrl = file.toURI().toString();

		service.sendMail("to@example.com", null, null, "subject", "body",
				Map.of("inline", fileUrl), Map.of("url.txt", fileUrl), null);
		MimeMultipart multipart = (MimeMultipart) message.getContent();
		assertEquals(3, multipart.getCount());
		verify(mailSender).send(message);

		CoreException error = assertThrows(CoreException.class,
				() -> service.sendMail("to@example.com", null, null, "subject", "body",
						Map.of("bad", "http://["), null, null));
		assertEquals("errors.core.message.mail.unknown", error.getMessage());
	}

	@Test
	public void marksInlineOnSaveMustAndSkipsAlreadySentMail() throws Exception {
		Mail mail = new Mail("subject", "body", "to@example.com", null);
		mail.getInlines().put("inline", "file.txt");
		when(dao.saveOrUpdate(mail)).thenReturn(mail);
		assertEquals(mail, service.saveMust(mail));
		assertTrue(mail.isHasAttachment());
		mail.setSend(true);
		assertTrue(service.sendMail(mail));
		verify(mailSender, never()).send(message);
		verify(dao, org.mockito.Mockito.times(2)).saveOrUpdate(mail);
	}

	@Test
	public void loadsUnsentMailsAndInitializesCollections() throws Exception {
		Mail first = new Mail("first", "body", "to@example.com", null);
		Mail second = new Mail("second", "body", "to@example.com", null);
		when(dao.getListPageable(any(), any(), eq(0), eq(10))).thenReturn(List.of(first, second));

		assertEquals(2, service.getNoneSendMails(0, 10).size());
		verify(dao).getListPageable(any(), eq(new String[] { "sort", "oid" }), eq(0), eq(10));
	}

	@Test
	public void recordsSuccessfulAndFailedSend() throws Exception {
		Mail mail = new Mail("subject", "body", "to@example.com", null);
		mail.setMimeType("text/html; charset=UTF-8");
		when(dao.saveOrUpdate(mail)).thenReturn(mail);
		assertTrue(service.sendMail(mail));
		assertTrue(mail.isSend());
		message.saveChanges();
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		message.writeTo(output);
		String rawMessage = output.toString(StandardCharsets.UTF_8);
		assertTrue(rawMessage, rawMessage.toLowerCase().contains("content-type: text/html; charset=utf-8"));
		assertEquals(1, mail.getRetry());

		Mail failed = new Mail("subject", "body", "to@example.com", null);
		doThrow(new RuntimeException("smtp down")).when(mailSender).send(message);
		when(mailSender.createMimeMessage()).thenReturn(message);
		when(dao.saveOrUpdate(failed)).thenReturn(failed);
		assertFalse(service.sendMail(failed));
		assertFalse(failed.isSend());
		assertEquals(1, failed.getRetry());
	}
}
