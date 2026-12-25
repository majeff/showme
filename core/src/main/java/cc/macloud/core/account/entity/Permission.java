/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.entity.Permission
   Module Description   : 帳號與授權：資料模型

   Date Created      : 2008/4/16
   Original Author   : jeffma
   Team              :
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.hibernate.annotations.GenericGenerator;

import cc.macloud.core.common.entity.BaseEntity;

/**
 * @author jeffma
 */
@Entity
@Table(name = "CORE_ACC_PERMISSION")
@NamedQuery(name = "searchPermissions", query = "from Permission o where o.key like :key and o.key in (:keys)")
public class Permission extends BaseEntity {

	/** serialVersionUID */
	private static final long serialVersionUID = 2834792225210525456L;

	public enum Type {
		/** 系统 */
		SYSTEM("系统"),
		/** 角色 */
		ROLE("角色"),
		/** 群组 */
		GROUP("群组"),
		/** 其他 */
		OTHER("其他"),
		/** 主管 */
		MANAGER("主管"),
		/** 目錄 */
		CATEGORY("目錄");
		String desc;

		Type(String desc) {
			this.desc = desc;
		}

		public String getCode() {
			return name();
		}

		public String getDesc() {
			return desc;
		}
	};

	@Column(name = "PERMISSION_KEY", length = 30, updatable = false, nullable = false)
	private String key;
	@Id
	@GeneratedValue(generator = "assigned")
	@GenericGenerator(name = "assigned", strategy = "assigned")
	@Column(name = "PERMISSION_NAME", length = 50)
	private String name;
	@Enumerated(EnumType.STRING)
	@Column(name = "PERMISSION_TYPE", length = 20, updatable = false, nullable = false)
	private Type type = Type.OTHER;
	@Column(name = "PERMISSION_DESC", length = 200)
	private String description;

	/** default constructors */
	public Permission() {
		super();
	}

	/** default constructors */
	public Permission(String key, String description, Type type) {
		this.key = key;
		this.description = description;
		this.type = type;
		this.setName((type.name() + "_" + key).toUpperCase());// NOPMD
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
	 * @return the permissionKey
	 */
	public String getKey() {
		return key;
	}

	/**
	 * @param permissionKey
	 *           the permissionKey to set
	 */
	public void setKey(String permissionKey) {
		this.key = permissionKey;
	}

	/**
	 * @return the key/description
	 */
	public String getKeyDesc() {
		return key + "/" + description;
	}

	/**
	 * @return the name/description
	 */
	public String getNameDesc() {
		return name + "/" + description;
	}

	/**
	 * @return the type
	 */
	public Type getType() {
		return type;
	}

	/**
	 * @param type
	 *           the type to set
	 */
	public void setType(Type type) {
		this.type = type;
	}

	/**
	 * @return the name
	 */
	public String getName() {
		if (name == null) {
			name = (type.name() + "_" + key).toUpperCase();
		}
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
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE).append("key", this.key)
				.append("type", this.type).toString();
	}

}
