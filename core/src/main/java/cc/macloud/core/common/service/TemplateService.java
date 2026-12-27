/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.service.TemplateService
   Module Description   : 共用基礎功能：服務介面
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.service;

import java.util.Map;

import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.message.entity.Mail;

/**
 * @author jeffma
 *
 */
public interface TemplateService {

	/**
	 * @param templateName
	 *           template name
	 * @param objs
	 *           input data
	 * @return result string
	 * @throws CoreException
	 *             `errors.core.common.template.missing`：樣板不存在；
	 *             `errors.core.common.template.unknown`：讀取或解析樣板失敗
	 */
	public String format(String templateName, Map<String, Object> objs) throws CoreException;

	/**
	 * @param template
	 * @param objs
	 * @return string
	 * @throws CoreException `errors.core.common.template.unknown`：解析樣板或套用值失敗
	 */
	public String formatByStringTemplate(String template, Map<String, Object> objs) throws CoreException;

	/**
	 * @param template
	 * @param name
	 * @param values
	 * @return string
	 * @throws CoreException
	 *             `errors.core.common.template.invalidInput`：名稱與值數量不一致；
	 *             `errors.core.common.template.unsupported`：實作不支援字串樣板
	 */
	public String formatByString(String template, String[] name, Object[] values) throws CoreException;

	/**
	 * @param templateName
	 * @param objs
	 * @return
	 * @throws CoreException
	 *             `errors.core.common.template.missing`：郵件樣板不存在；
	 *             `errors.core.common.template.unknown`：解析郵件樣板失敗
	 */
	public Mail formatToMail(String templateName, Map<String, Object> objs) throws CoreException;
}
