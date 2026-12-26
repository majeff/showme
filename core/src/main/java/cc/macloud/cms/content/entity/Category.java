/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.cms.content.entity.Category
   Module Description   : CMS 內容管理：資料模型

   Date Created      : 2012/5/17
   Original Author   : jeffma
   Team              :
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.cms.content.entity;

import java.util.UUID;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;

import cc.macloud.core.common.entity.BaseEntity;

/**
 * 網站 sitemap 定義
 *
 * @author jeffma
 */
@Entity
@Cacheable
@Table(name = "CMS_CATEGORY_MAIN")
public class Category extends BaseEntity {

	/** serialVersionUID */
	private static final long serialVersionUID = -1495964645397670531L;

	/** uuid, PK, 自動產生 */
	@Id
	@GeneratedValue(generator = "gen_uuid2")
	@GenericGenerator(name = "gen_uuid2", strategy = "uuid2")
	@Column(name = "OBJ_UUID", length = 36)
	public UUID uuid;

	/** name, 目錄簡短名稱 */
	@Column(name = "CATEGORY_NAME", length = 10)
	public String name;
	/** description, 目錄說明 */
	@Column(name = "CATEGORY_DESC", length = 30)
	public String description;
	/** site, 網站HOSTNAME */
	@Column(name = "SITE", length = 50)
	public String site = "localhost";

	/** template, 對應主樣板名稱 */
	@Column(name = "TEMPLATE_CODE", length = 50)
	public String template;
	/** parent, 上一層目錄 */
	@ManyToOne(fetch = FetchType.EAGER, optional = true)
	@JoinColumn(name = "PARENT_UUID", referencedColumnName = "OBJ_UUID")
	@NotFound(action = NotFoundAction.IGNORE)
	public Category parent;

	/**
	 * @return the uuid
	 */
	public UUID getUuid() {
		return uuid;
	}

	/**
	 * @param uuid
	 *           the uuid to set
	 */
	public void setUuid(UUID uuid) {
		this.uuid = uuid;
	}

	/**
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	/**
	 * @param name
	 *           the name to set
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * @return the description
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * @param description
	 *           the description to set
	 */
	public void setDescription(String description) {
		this.description = description;
	}

	/**
	 * @return the site
	 */
	public String getSite() {
		return site;
	}

	/**
	 * @param site
	 *           the site to set
	 */
	public void setSite(String site) {
		this.site = site;
	}

	/**
	 * @return the template
	 */
	public String getTemplate() {
		return template;
	}

	/**
	 * @param template
	 *           the template to set
	 */
	public void setTemplate(String template) {
		this.template = template;
	}

	/**
	 * @return the parent
	 */
	public Category getParent() {
		return parent;
	}

	/**
	 * @param parent
	 *           the parent to set
	 */
	public void setParent(Category parent) {
		this.parent = parent;
	}

}
