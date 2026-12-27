/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.message.entity.Mail
   Module Description   : 郵件：資料模型
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.message.entity;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Lob;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import cc.macloud.core.common.entity.BaseEntity;
import cc.macloud.core.common.utils.StringUtils;

/**
 * 電子郵件物件. 待發送電子郵件先以此物件暫存於資料庫. 並以資料庫 Transaction 確保資料同步.
 *
 * @author jeffma
 */
@Entity
@Table(name = "CORE_MAIL_MAIN")
public class Mail extends BaseEntity {

	/** serialVersionUID */
	private static final long serialVersionUID = 2640687417205677551L;
	public static final int LEVEL_HIGH = 100;
	public static final int LEVEL_NORMAL = 200;
	public static final int LEVEL_LOW = 300;
	public static final String MIME_TYPE_HTML_UTF8 = "text/html; charset=UTF-8";

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "seq_mail")
	@SequenceGenerator(name = "seq_mail", sequenceName = "SEQ_MAIL")
	@Column(name = "MAIL_OID")
	private Long oid;
	@Column(name = "MAIL_SUBJECT", length = 200)
	private String subject;
	@Lob
	@Column(name = "MAIL_BODY", updatable = false)
	private String body;
	@Column(name = "MAIL_MIME_TYPE", length = 100)
	private String mimeType = MIME_TYPE_HTML_UTF8;
	@Column(name = "MAIL_TO", length = 1000)
	private String to;
	@Column(name = "MAIL_CC", length = 1000)
	private String cc;
	@Column(name = "MAIL_BCC", length = 1000)
	private String bcc;
	@Column(name = "MAIL_FROM", length = 50)
	private String from;
	/** 是否已寄送旗標 */
	@Column(name = "IS_SEND")
	private boolean send = false;
	/** 重試次數, if retry 3 time, this mail will be hold. */
	@Column(name = "MAIL_RETRY")
	private int retry = 0;
	/** 優先序 */
	@Column(name = "MAIL_LEVEL", length = 3)
	private int sort = LEVEL_NORMAL;
	/** 內崁物件 */
	@ElementCollection
	@JoinTable(name = "CORE_MAIL_INLINE", joinColumns = @JoinColumn(name = "MAIL_OID"))
	@MapKeyColumn(name = "FILE_NAME", length = 100)
	@Column(name = "FILE_LOCATION", nullable = false, length = 500)
	private Map<String, String> inlines;
	/** 附件 */
	@ElementCollection
	@JoinTable(name = "CORE_MAIL_ATTACH", joinColumns = @JoinColumn(name = "MAIL_OID"))
	@MapKeyColumn(name = "CONTENT_ID", length = 100)
	@Column(name = "FILE_LOC", nullable = false, length = 500)
	private Map<String, String> attachments;
	/** 寄送時間 */
	@Column(name = "SEND_DATE")
	private Date sendDT;
	@Column(name = "MAIL_FUNC_CODE", length = 50)
	private String functionCode;
	/** 是否有附檔 */
	@Column(name = "HAS_ATTACHMENT")
	private boolean hasAttachment = false;

	/** default constructors */
	@SuppressWarnings("unused")
	private Mail() {
	}

	/** default constructors */
	public Mail(String subject, String body, String to, String cc) {
		this.subject = subject;
		this.body = body;
		this.to = to;
		this.cc = cc;
		this.sendDT = Calendar.getInstance().getTime();
	}

	/**
	 * @return the attachments
	 */
	public Map<String, String> getAttachments() {
		if (attachments == null) {
			attachments = new HashMap<String, String>();
		}
		return attachments;
	}

	/**
	 * @return the hasAttachment
	 */
	public boolean isHasAttachment() {
		return hasAttachment;
	}

	/**
	 * @param hasAttachment
	 *           the hasAttachment to set
	 */
	public void setHasAttachment(boolean hasAttachment) {
		this.hasAttachment = hasAttachment;
	}

	/**
	 * @param attachments
	 *           the attachments to set
	 */
	public void setAttachments(Map<String, String> attachments) {
		this.attachments = attachments;
	}

	/**
	 * @return the bcc
	 */
	public String getBcc() {
		return bcc;
	}

	/**
	 * @param bcc
	 *           the bcc to set
	 */
	public void setBcc(String bcc) {
		this.bcc = bcc;
	}

	/**
	 * @return the from
	 */
	public String getFrom() {
		return from;
	}

	/**
	 * @param from
	 *           the from to set
	 */
	public void setFrom(String from) {
		this.from = from;
	}

	/**
	 * @return the body
	 */
	public String getBody() {
		return body;
	}

	/**
	 * @param body
	 *           the body to set
	 */
	public void setBody(String body) {
		this.body = body;
	}

	/**
	 * @return 郵件本文 MIME type
	 */
	public String getMimeType() {
		return mimeType;
	}

	/**
	 * @param mimeType 郵件本文 MIME type
	 */
	public void setMimeType(String mimeType) {
		this.mimeType = mimeType;
	}

	/**
	 * @return the cc
	 */
	public String getCc() {
		return cc;
	}

	/**
	 * @param cc
	 *           the cc to set
	 */
	public void setCc(String cc) {
		this.cc = cc;
	}

	/**
	 * @return the inlines
	 */
	public Map<String, String> getInlines() {
		if (inlines == null) {
			inlines = new HashMap<String, String>();
		}
		return inlines;
	}

	/**
	 * @param inlines
	 *           the inlines to set
	 */
	public void setInlines(Map<String, String> inlines) {
		this.inlines = inlines;
	}

	/**
	 * @return the oid
	 */
	public Long getOid() {
		return oid;
	}

	/**
	 * @param oid
	 *           the oid to set
	 */
	public void setOid(Long oid) {
		this.oid = oid;
	}

	/**
	 * @return the retry
	 */
	public int getRetry() {
		return retry;
	}

	/**
	 * @param retry
	 *           the retry to set
	 */
	public void setRetry(int retry) {
		this.retry = retry;
	}

	/**
	 * @return the send
	 */
	public boolean isSend() {
		return send;
	}

	/**
	 * @param send
	 *           the send to set
	 */
	public void setSend(boolean send) {
		this.send = send;
	}

	/**
	 * @return the sendDT
	 */
	public Date getSendDT() {
		return sendDT;
	}

	/**
	 * @param sendDT
	 *           the sendDT to set
	 */
	public void setSendDT(Date sendDT) {
		this.sendDT = sendDT;
	}

	/**
	 * @return the sort
	 */
	public int getSort() {
		return sort;
	}

	/**
	 * @param sort
	 *           the sort to set
	 */
	public void setSort(int sort) {
		this.sort = sort;
	}

	/**
	 * @return the subject
	 */
	public String getSubject() {
		return subject;
	}

	/**
	 * @param subject
	 *           the subject to set
	 */
	public void setSubject(String subject) {
		this.subject = subject;
	}

	/**
	 * @return the to
	 */
	public String getTo() {
		return to;
	}

	/**
	 * @param to
	 *           the to to set
	 */
	public void setTo(String to) {
		this.to = to;
	}

	/**
	 * @return the functionCode
	 */
	public String getFunctionCode() {
		return functionCode;
	}

	/**
	 * @param functionCode
	 *           the functionCode to set
	 */
	public void setFunctionCode(String functionCode) {
		this.functionCode = functionCode;
	}

	public Mail addBcc(String name, String email) {
		if (StringUtils.isNotBlank(email)) {
			if (StringUtils.isNotBlank(bcc)) {
				bcc += ",";
			} else {
				bcc = "";
			}
			if (StringUtils.isNotBlank(name)) {
				bcc += "\"" + name + "\" <" + email + ">";
			} else {
				bcc += "<" + email + ">";
			}
		}
		return this;
	}

	public Mail addTo(String name, String email) {
		if (StringUtils.isNotBlank(email)) {
			if (StringUtils.isNotBlank(to)) {
				to += ",";
			} else {
				to = "";
			}
			if (StringUtils.isNotBlank(name)) {
				to += "\"" + name + "\" <" + email + ">";
			} else {
				to += "<" + email + ">";
			}
		}
		return this;
	}

	public Mail addCc(String name, String email) {
		if (StringUtils.isNotBlank(email)) {
			if (StringUtils.isNotBlank(cc)) {
				cc += ",";
			} else {
				cc = "";
			}
			if (StringUtils.isNotBlank(name)) {
				cc += "\"" + name + "\" <" + email + ">";
			} else {
				cc += "<" + email + ">";
			}
		}
		return this;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Mail [oid=");
		builder.append(oid);
		builder.append(", retry=");
		builder.append(retry);
		builder.append(", sendDT=");
		builder.append(sendDT);
		builder.append(", subject=");
		builder.append(subject);
		builder.append(", to=");
		builder.append(to);
		builder.append(", send=");
		builder.append(send);
		builder.append("]");
		return builder.toString();
	}

}
