/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.entity.Menu
   Module Description   : 共用基礎功能：資料模型

   Date Created      : 2009/10/20
   Original Author   : jeff.ma
   Team              :
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.entity;

import java.util.Map;
import java.util.TreeMap;

import jakarta.persistence.Cacheable;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;

import cc.macloud.core.common.utils.StringUtils;

/**
 * @author jeff.ma
 */
@Entity
@Cacheable
@Table(name = "CORE_MENU_MAIN")
public class Menu extends BaseEntity {

	/** serialVersionUID */
	private static final long serialVersionUID = -9019681355004568482L;

	@Id
	@Column(name = "MENU_KEY", length = 30)
	private String key;
	@Column(name = "MENU_DESC", length = 60)
	private String description;
	@MapKeyColumn(name = "OPTION_CODE", length = 30)
	@OneToMany(mappedBy = "menu", cascade = { CascadeType.ALL }, fetch = FetchType.EAGER, orphanRemoval = true)
	@OrderBy(value = "sortOrder")
	private Map<String, Option> options;
	@Column(name = "MENU_TYPE", length = 1)
	private String type = "M";
	@Column(name = "MENU_MEMO", length = 500)
	private String memo;

	/** default constructor */
	public Menu() {
	}

	/** default constructor */
	public Menu(String key, String description) {
		this.key = key;
		this.description = description;
	}

	/** default constructor */
	public Menu(String key, String description, String type) {
		this.key = key;
		this.description = description;
		this.type = type;
	}

	/**
	 * @return the type
	 */
	public String getType() {
		return type;
	}

	/**
	 * @param type
	 *           the type to set
	 */
	public void setType(String type) {
		this.type = type;
	}

	/**
	 * @return the memo
	 */
	public String getMemo() {
		return memo;
	}

	/**
	 * @param memo
	 *           the memo to set
	 */
	public void setMemo(String memo) {
		this.memo = memo;
	}

	/**
	 * @return the key
	 */
	public String getKey() {
		return key;
	}

	/**
	 * @param key
	 *           the key to set
	 */
	public void setKey(String key) {
		this.key = key;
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
	 * @return the options
	 */
	public Map<String, Option> getOptions() {
		if (options == null) {
			options = new TreeMap<String, Option>();
		}
		return options;
	}

	public Menu addOption(String key, String value) {
		if (StringUtils.isBlank(key) || StringUtils.isBlank(value)) {
			throw new RuntimeException("addOption empty key/value.");
		}
		int sort = 0;
		for (Option o : getOptions().values()) {
			if (o.getSortOrder() > sort) {
				sort = o.getSortOrder();
			}
		}
		Option opt = new Option(key, value, this, sort + 1);
		getOptions().put(key, opt);
		return this;
	}

	public Menu addOption(String key, String value, String memo1, String memo2) {
		if (StringUtils.isBlank(key) || StringUtils.isBlank(value)) {
			try {
				throw new RuntimeException("addOption empty key/value.");
			} catch (Exception ex) {
				LoggerFactory.getLogger(getClass()).debug("addOption empty key/value.", ex);
			}
		}
		Option opt = new Option(key, value, this, getOptions().size(), memo1, memo2);
		getOptions().put(key, opt);
		return this;
	}

	public Menu addOption(String key, String value, int sort, String memo1, String memo2) {
		if (StringUtils.isBlank(key) || StringUtils.isBlank(value)) {
			try {
				throw new RuntimeException("addOption empty key/value.");
			} catch (Exception ex) {
				LoggerFactory.getLogger(getClass()).debug("addOption empty key/value.", ex);
			}
		}
		Option opt = new Option(key, value, this, sort, memo1, memo2);
		getOptions().put(key, opt);
		return this;
	}

	/**
	 * @param options
	 *           the options to set
	 */
	public void setOptions(Map<String, Option> options) {
		this.options = options;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "Menu [key=" + key + ", options=" + options + "]";
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see java.lang.Object#clone()
	 */
	@Override
	public Menu clone() throws CloneNotSupportedException { // NOPMD
		Menu clone = new Menu();
		BeanUtils.copyProperties(this, clone, new String[] { "modifyDate", "options" });
		for (Option opt : this.options.values()) {
			Option cloneOpt = opt.clone();
			cloneOpt.setMenu(clone);
			clone.getOptions().put(cloneOpt.getCode(), cloneOpt);
		}
		return clone;
	}

}
