/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.service.impl.UrlTemplateServiceImpl
   Module Description   : 共用基礎功能：服務實作
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.service.impl;

import java.io.IOException;
import java.io.Serializable;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.TemplateService;
import cc.macloud.core.common.utils.StringUtils;
import cc.macloud.core.message.entity.Mail;

/**
 * @author jeffma
 *
 */
public class UrlTemplateServiceImpl implements TemplateService, Serializable {

	/** serialVersionUID */
	private static final long serialVersionUID = 4557788151654954161L;
	/** logger */
	private final Logger logger = LoggerFactory.getLogger(getClass());
	/** response encoding */
	private String encoding = "UTF-8";
	/** templateMapping, for (template name, url) */
	private Map<String, String> templateMapping = new HashMap<String, String>();
	// /** PROXY_HOST, defaut: null (none use) */
	// private String proxyHost = null;
	// /** PROXY_PORT, default: 8080 */
	// private int proxyPort = 8080;
	/** timeOut (milliseconds) */
	private int timeout = 1000;

	/** default constructors */
	public UrlTemplateServiceImpl() {
		super();
	}

	/**
	 * @param encoding
	 *           the encoding to set
	 */
	public void setEncoding(String encoding) {
		this.encoding = encoding;
	}

	/**
	 * @param templateMapping
	 *           the templateMapping to set
	 */
	public void setTemplateMapping(Map<String, String> templateMapping) {
		this.templateMapping = templateMapping;
	}

	/**
	 * @param timeout
	 *           the timeout to set
	 */
	public void setTimeout(int timeout) {
		this.timeout = timeout;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.template.service.TemplateService#format(java.lang.String, java.util.Map)
	 */

	public String format(String templateName, Map<String, Object> objs) throws CoreException {
		try {
			String uri = templateMapping.getOrDefault(templateName, templateName);
			String charset = encoding == null ? "UTF-8" : encoding;
			if (objs != null) {
				for (Map.Entry<String, Object> entry : objs.entrySet()) {
					uri += (uri.contains("?") ? "&" : "?") + URLEncoder.encode(entry.getKey(), charset) + "="
							+ URLEncoder.encode(String.valueOf(entry.getValue()), charset);
				}
			}

			HttpClient.Builder clientBuilder = HttpClient.newBuilder();
			HttpRequest.Builder requestBuilder = HttpRequest.newBuilder(URI.create(uri)).GET();
			if (timeout > 0) {
				Duration duration = Duration.ofMillis(timeout);
				clientBuilder.connectTimeout(duration);
				requestBuilder.timeout(duration);
			}
			if (encoding != null) {
				requestBuilder.header("Content-Type", "text/html; charset=" + encoding);
			}

			logger.info("In:{}", uri);
			HttpResponse<byte[]> response = clientBuilder.build().send(requestBuilder.build(),
					HttpResponse.BodyHandlers.ofByteArray());
			String result = new String(response.body(), charset);
			logger.debug("Out[status={}]:{}", response.statusCode(), result);
			return result;
		} catch (IOException | InterruptedException e) {
			if (e instanceof InterruptedException) {
				Thread.currentThread().interrupt();
			}
			throw new CoreException("errors.core.common.template.invalidUrl", e, templateName);
		} catch (IllegalArgumentException e) {
			throw new CoreException("errors.core.common.template.invalidUrl", e, templateName);
		}
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.template.service.TemplateService#formatByString(java.lang.String, java.lang.String[],
	 * java.lang.Object[])
	 */

	public String formatByString(String template, String[] name, Object[] values) throws CoreException {
		throw new CoreException("errors.core.common.template.unsupported", "URL");
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.template.service.TemplateService#formatByStringTemplate(java.lang.String, java.util.Map)
	 */

	public String formatByStringTemplate(String template, Map<String, Object> objs) throws CoreException {
		throw new CoreException("errors.core.common.template.unsupported", "URL");
	}

	public Mail formatToMail(String templateName, Map<String, Object> objs) throws CoreException {
		String body = format(templateName, objs);
		String subject = StringUtils.parseTitle(body);
		Mail mail = new Mail(subject, body, null, null);
		mail.setMimeType("text/html; charset=" + encoding);
		return mail;
	}

}
