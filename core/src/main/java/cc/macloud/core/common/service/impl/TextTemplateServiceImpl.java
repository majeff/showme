package cc.macloud.core.common.service.impl;

import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cc.macloud.core.account.utils.AdminHelper;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.TemplateService;
import cc.macloud.core.common.utils.DateUtils;
import cc.macloud.core.common.utils.StringUtils;
import cc.macloud.core.message.entity.Mail;

/**
 * 有限語法的文字樣板服務；不執行任意方法或運算式。
 */
public class TextTemplateServiceImpl implements TemplateService {

	private static final Pattern PLACEHOLDER = Pattern
			.compile("\\$\\{(?:(html):)?([A-Za-z_][A-Za-z0-9_]*(?:\\.[A-Za-z_][A-Za-z0-9_]*)*)\\}");
	private String pathPrefix = "template/";

	public void setPathPrefix(String pathPrefix) {
		this.pathPrefix = pathPrefix.endsWith("/") ? pathPrefix : pathPrefix + "/";
	}

	@Override
	public String format(String templateName, Map<String, Object> objs) throws CoreException {
		validateTemplateName(templateName);
		String resource = pathPrefix + templateName + ".txt";
		try (InputStream input = getClass().getClassLoader().getResourceAsStream(resource)) {
			if (input == null) {
				throw new CoreException("errors.core.common.template.missing", templateName);
			}
			return formatByStringTemplate(new String(input.readAllBytes(), StandardCharsets.UTF_8), objs);
		} catch (IOException e) {
			throw new CoreException("errors.core.common.template.unknown", e);
		}
	}

	@Override
	public String formatByStringTemplate(String template, Map<String, Object> objs) throws CoreException {
		if (template == null) {
			return "";
		}
		Map<String, Object> values = new HashMap<>();
		if (objs != null) {
			values.putAll(objs);
		}
		values.putIfAbsent("now", DateUtils.getCurrentTime());
		values.put("adminHelper", AdminHelper.getInstance());

		Matcher matcher = PLACEHOLDER.matcher(template);
		StringBuffer result = new StringBuffer();
		while (matcher.find()) {
			Object value;
			try {
				value = resolve(matcher.group(2), values);
			} catch (Exception e) {
				throw new CoreException("errors.core.common.template.unknown", e);
			}
			String replacement = value == null ? "" : String.valueOf(value);
			if (matcher.group(1) != null) {
				replacement = escapeHtml(replacement);
			}
			matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
		}
		matcher.appendTail(result);
		return result.toString();
	}

	@Override
	public String formatByString(String template, String[] name, Object[] values) throws CoreException {
		if (name == null && values == null) {
			return formatByStringTemplate(template, Map.of());
		}
		if (name == null || values == null || name.length != values.length) {
			throw new CoreException("errors.core.common.template.invalidInput", String.valueOf(name == null ? 0 : name.length),
					String.valueOf(values == null ? 0 : values.length));
		}
		Map<String, Object> objects = new HashMap<>();
		for (int i = 0; i < name.length; i++) {
			objects.put(name[i], values[i]);
		}
		return formatByStringTemplate(template, objects);
	}

	@Override
	public Mail formatToMail(String templateName, Map<String, Object> objs) throws CoreException {
		String body = format(templateName, objs);
		Mail mail = new Mail(StringUtils.parseTitle(body), body, null, null);
		mail.setMimeType(Mail.MIME_TYPE_HTML_UTF8);
		return mail;
	}

	private String escapeHtml(String value) {
		return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
				.replace("'", "&#39;");
	}

	private Object resolve(String expression, Map<String, Object> values) throws Exception {
		String[] path = expression.split("\\.");
		Object value = values.get(path[0]);
		for (int i = 1; i < path.length && value != null; i++) {
			if (value instanceof Map<?, ?>) {
				value = ((Map<?, ?>) value).get(path[i]);
				continue;
			}
			if ("class".equals(path[i])) {
				return null;
			}
			Object next = null;
			for (PropertyDescriptor descriptor : Introspector.getBeanInfo(value.getClass()).getPropertyDescriptors()) {
				if (descriptor.getName().equals(path[i]) && descriptor.getReadMethod() != null) {
					next = descriptor.getReadMethod().invoke(value);
					break;
				}
			}
			value = next;
		}
		return value;
	}

	private void validateTemplateName(String templateName) throws CoreException {
		if (!StringUtils.isNotBlank(templateName) || !templateName.matches("[A-Za-z0-9_.\\-/]+")
				|| templateName.contains("..") || templateName.startsWith("/")) {
			throw new CoreException("errors.core.common.template.missing", templateName);
		}
	}
}
