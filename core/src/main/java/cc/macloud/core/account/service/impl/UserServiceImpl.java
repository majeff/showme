/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.service.impl.UserServiceImpl
   Module Description   : 帳號與授權：服務實作
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.account.service.impl;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.security.SecureRandom;
import java.util.Set;

import org.hibernate.Hibernate;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.RecoverableDataAccessException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import cc.macloud.core.account.dao.UserDao;
import cc.macloud.core.account.entity.Group;
import cc.macloud.core.account.entity.Permission;
import cc.macloud.core.account.entity.Role;
import cc.macloud.core.account.entity.User;
import cc.macloud.core.account.entity.UserPermission;
import cc.macloud.core.account.service.GroupService;
import cc.macloud.core.account.service.PermissionService;
import cc.macloud.core.account.service.RoleService;
import cc.macloud.core.account.service.UserService;
import cc.macloud.core.common.dao.ObjectDao;
import cc.macloud.core.common.entity.UserDetails;
import cc.macloud.core.common.exception.CoreException;
import cc.macloud.core.common.service.TemplateService;
import cc.macloud.core.common.service.impl.DomainServiceImpl;
import cc.macloud.core.common.utils.StringUtils;
import cc.macloud.core.common.utils.dao.CommonCriteria;
import cc.macloud.core.message.entity.Mail;
import cc.macloud.core.message.service.MailService;

/**
 * @author jeffma
 */
public class UserServiceImpl extends DomainServiceImpl<User> implements UserService, InitializingBean {

	public final static int PASSWORD_LENGTH = 8;

	/** passwordEncoder, default: PlaintextPasswordEncoder() */
	@Autowired
	private PasswordEncoder passwordEncoder;
	/** templateService */
	@Autowired
	protected TemplateService templateService;
	/** mailService */
	@Autowired
	protected MailService mailService;
	/** groupService */
	@Autowired
	private GroupService groupService;
	/** roleService */
	@Autowired
	private RoleService roleService;
	@Autowired
	private PermissionService permissionService;
	private UserDao dao;
	private TransactionOperations transactionOperations;

	private String charSet = "23456789abcdefghijkmnpqrstuvwxyzABCDEFGHIJKMNPQRSTUVWXYZ";
	/**
	 * 若有設定, 則搜尋出的 user.groupName 必須以此開頭
	 */
	private String companyCode = null;
	/** maxError, default: 999 */
	private int maxError = 999;

	/** default constructors */
	public UserServiceImpl() {
		super();
		setDefaultSort(new String[] { "loginId asc" });
	}

	/**
	 * @param companyCode
	 *           the companyCode to set
	 */
	public void setCompanyCode(String companyCode) {
		this.companyCode = companyCode;
	}

	/**
	 * @param charSet
	 *           the charSet to set
	 */
	public void setCharSet(String charSet) {
		if (charSet != null) {
			this.charSet = charSet;
		}
	}

	/**
	 * @param maxError
	 *           the maxError to set
	 */
	public void setMaxError(int maxError) {
		this.maxError = maxError;
	}

	/**
	 * @param roleService
	 *           the roleService to set
	 */
	public void setRoleService(RoleService roleService) {
		this.roleService = roleService;
	}

	/**
	 * @param templateService
	 *           the templateService to set
	 */
	public void setTemplateService(TemplateService templateService) {
		this.templateService = templateService;
	}

	/**
	 * @param mailService
	 *           the mailService to set
	 */
	public void setMailService(MailService mailService) {
		this.mailService = mailService;
	}

	/**
	 * @param passwordEncoder
	 *           the passwordEncoder to set
	 */
	public void setPasswordEncoder(PasswordEncoder passwordEncoder) {
		this.passwordEncoder = passwordEncoder;
	}

	/**
	 * @param transactionOperations 設定初始化使用的交易操作
	 */
	public void setTransactionOperations(TransactionOperations transactionOperations) {
		this.transactionOperations = transactionOperations;
	}

	/**
	 * @param groupService
	 *           the groupService to set
	 */
	public void setGroupService(GroupService groupService) {
		this.groupService = groupService;
	}

	/**
	 * @param userDao
	 */
	@Override
	public void setDao(ObjectDao<User> userDao) {
		if (userDao instanceof UserDao) {
			this.dao = (UserDao) userDao;
		}
		super.setDao(userDao);
	}

	@Transactional(readOnly = false)
	public User changePassword(User user, String newPassword, String oldPassword) throws CoreException {
		if (user == null) {
			throw new CoreException("errors.core.account.user.missing");
		}
		if (!user.isEnabled()) {
			throw new CoreException("errors.core.account.user.invalidStatus", user.getLoginId());
		}
		if (validatePassword(user, oldPassword)) {
			user.setPassword(passwordEncoder.encode(newPassword));
			user.setNeedChangePassword(false);
			// 直接 update 不用 resetPermission
			user = super.save(user);
		} else {
			throw new CoreException("errors.core.account.user.invalidPassword");
		}
		return user;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.account.service.UserService#resetPassword(cc.macloud.core.account.entity.User, boolean)
	 */
	@Transactional(readOnly = false)
	public User resetPassword(User user, String password, boolean isSendEmail) throws CoreException {
		if (StringUtils.isBlank(password)) {
			password = getRandPassword();
		}
		user.setPassword(passwordEncoder.encode(password));
		user.setNeedChangePassword(true);
		logger.debug("reset password, user:{}", user.getLoginId());
		// 直接 update 不用 resetPermission
		user = super.save(user);
		if (isSendEmail) {
			Map<String, Object> m = new HashMap<String, Object>();
			m.put("userObj", user);
			m.put("newPassword", password);
			Mail mail = templateService.formatToMail("account/User.resetPassword", m);
			mail.addTo(user.getNameNative(), user.getEmail());
			mailService.save(mail);
		}
		return user;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.account.service.UserService#validatePassword(cc.macloud.core.account.entity.User,
	 * java.lang.String)
	 */
	@Transactional(readOnly = false)
	public boolean validatePassword(User user, String password) throws CoreException {
		boolean valid = false;
		boolean update = false;

		valid = passwordEncoder.matches(user.getPassword(), password);
		logger.debug("validate password, user:{}", user.getUsername());
		if (valid && (user.getErrorCount() > 0)) {
			user.setErrorCount(0);
			update = true;
		} else if (!valid) {
			user.setErrorCount(user.getErrorCount() + 1);
			if (user.getErrorCount() >= maxError) {
				user.setAccountNonLocked(false);
			}
			update = true;
		}

		if (update) {
			super.save(user);
		}
		return valid;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.account.service.UserService#getByGroup(java.lang.String)
	 */
	public List<User> getByGroup(String groupKey) throws CoreException {
		CommonCriteria cri = new CommonCriteria();
		cri.addEq("group.code", groupKey);
		List<User> users = super.getList(0, -1, cri, null);
		return users;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.account.service.UserService#getByRole(java.lang.String,
	 * cc.macloud.core.account.entity.Role.Type)
	 */
	public List<User> getByRole(String roleKey, Role.Type type, String groupCode) throws CoreException {
		Role role = roleService.get(roleKey, type);
		return dao.getByRole(role);
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.common.service.impl.DomainServiceImpl#save(java.lang.Object)
	 */
	@Override
	@Transactional(readOnly = false)
	public User save(User entity) throws CoreException {
		if (StringUtils.isNotBlank(companyCode) && !entity.getGroupCode().startsWith(companyCode)) {
			throw new CoreException("errors.core.account.user.permissionDenied", entity.getUsername(), companyCode);
		}
		resetPermissions(entity);
		return super.save(entity);
	}

	/**
	 * @param user
	 */
	private void resetPermissions(User user) {
		Set<String> newPermissionNames = new HashSet<String>();

		// check roles
		for (Role role : user.getRoles()) {
			logger.debug("role:{}", role);
			if (role == null) {
				break;
			}
			for (Permission permission : role.getPermissions().values()) {
				newPermissionNames.add(permission.getName());
				if (user.getPermissions().get(permission.getName()) == null) {
					user.getPermissions().put(permission.getName(),
							new UserPermission(user, permission.getName(), permission.getType()));
				}
			}
		}

		// check group
		Role role = user.getGroup().getRole();
		for (Permission permission : role.getPermissions().values()) {
			newPermissionNames.add(permission.getName());
			if (user.getPermissions().get(permission.getName()) == null) {
				user.getPermissions().put(permission.getName(),
						new UserPermission(user, permission.getName(), permission.getType()));
			}
		}

		List<String> removeList = new ArrayList<String>();
		for (UserPermission p : user.getPermissions().values()) {
			if (!newPermissionNames.contains(p.getPermissionKey())) {
				removeList.add(p.getPermissionKey());
			}
		}
		for (String key : removeList) {
			user.getPermissions().remove(key);
		}
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.common.service.impl.DomainServiceImpl#get(java.io.Serializable)
	 */
	@Override
	public User get(Serializable oid) throws CoreException {
		User user = super.get(oid);
		if (user != null) {
			if (StringUtils.isNotBlank(companyCode)
					&& (user.getGroupCode() == null || !user.getGroupCode().startsWith(companyCode))) {
				logger.error("錯誤 companyCode, username:{}, groupName:{}, companyCode:{}", new Object[] {
						user.getUsername(), user.getGroupCode(), companyCode });
				return null;
			}
			Hibernate.initialize(user.getRoles());
			Hibernate.initialize(user.getPermissions());
		}
		return user;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see org.springframework.security.userdetails.UserDetailsService#loadUserByUsername(java.lang.String)
	 */
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException, DataAccessException {
		UserDetails entity = null;
		try {
			entity = get(username);
		} catch (CoreException e) {
			e.printStackTrace();
			throw new RecoverableDataAccessException(e.getMessage());
		}
		if (entity == null) {
			throw new UsernameNotFoundException(username);
		}
		return entity;
	}

	public String getRandPassword() {
		return getRandPassword(PASSWORD_LENGTH);
	}

	private String getRandPassword(int length) {
		StringBuilder sb = new StringBuilder(length);
		SecureRandom random = new SecureRandom();
		for (int i = 0; i < length; i++) {
			sb.append(charSet.charAt(random.nextInt(charSet.length())));
		}
		return sb.toString();
	}

	/**
	 * 初始化系統管理員，首次建立時輸出一次性初始密碼。
	 */
	@Override
	public void afterPropertiesSet() throws Exception {
		transactionOperations.executeWithoutResult(status -> {
			if (getDao().get(UserService.ADMIN_LOGIN) != null) {
				return;
			}
			Group group = groupService.get(GroupService.SYSTEM_GROUP);
			Role adminRole = roleService.get(PermissionService.ADMIN_KEY, Role.Type.SYSTEM);
			String password = getRandPassword(UserService.ADMIN_PASSWORD_LENGTH);
			User admin = new User(UserService.ADMIN_LOGIN);
			admin.setNameNative("系統管理員");
			admin.setGroup(group);
			admin.getRoles().add(group.getRole());
			admin.getRoles().add(adminRole);
			admin.setPassword(passwordEncoder.encode(password));
			admin.setNeedChangePassword(true);
			resetPermissions(admin);
			getDao().saveOrUpdate(admin);
			logger.warn("已建立系統管理員：admin；初始密碼僅顯示一次：{}；首次登入後請立即變更。", password);
		});
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.account.service.UserService#getByPermission(java.lang.String,
	 * cc.macloud.core.account.entity.Permission.Type)
	 */
	public List<User> getByPermission(String permissionKey, Permission.Type type, String groupCode) {
		Permission p = permissionService.get(permissionKey, type);
		return dao.getByPermission(p);
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.account.service.UserService#createUser(cc.macloud.core.account.entity.User,
	 * java.lang.String, java.lang.String, boolean)
	 */
	@Transactional(readOnly = false)
	public User createUser(User entity, String password, String groupCode, boolean isSendEmail) throws CoreException {
		if (StringUtils.isNotBlank(companyCode) && !groupCode.startsWith(companyCode)) {
			throw new CoreException("errors.core.account.user.permissionDenied", entity.getUsername(), groupCode, companyCode);
		}
		entity.setLoginId(entity.getUsername().toLowerCase());

		if (get(entity.getUsername()) != null) {
			throw new CoreException("帳號重覆", entity.getUsername());
		}

		Group group = groupService.get(groupCode);
		if (group == null) {
			throw new CoreException("群組/部門不存在，請確認", groupCode);
		}
		entity.setGroup(group);
		entity.getRoles().add(group.getRole());

		if (StringUtils.isBlank(password)) {
			password = getRandPassword();
		}
		entity.setPassword(passwordEncoder.encode(password));
		resetPermissions(entity);
		entity = super.save(entity);

		if (isSendEmail) {
			Map<String, Object> m = new HashMap<String, Object>();
			m.put("userObj", entity);
			m.put("password", password);
			Mail mail = templateService.formatToMail("account/User.create", m);
			mail.addTo(entity.getNameNative(), entity.getEmail());
			mailService.save(mail);
		}

		return entity;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.common.service.impl.DomainServiceImpl#getList(int, int,
	 * cc.macloud.core.common.dao.impl.CommonCriteria, java.lang.String[])
	 */
	@Override
	public List<User> getList(int firstResult, int maxResults, CommonCriteria criteria, String[] sortOrder)
			throws CoreException {
		return this.getListByRole(firstResult, maxResults, criteria, sortOrder, null, null);
	}

	public List<User> getListByRole(int firstResult, int maxResults, CommonCriteria criteria, String[] sortOrder,
			Role.Type roleType, String roleKey) throws CoreException {
		if (StringUtils.isNotBlank(companyCode)) {
			if (criteria == null) {
				criteria = new CommonCriteria();
			}

			String groupName = criteria.getRlike() == null ? null : criteria.getRlike().get("groupName");
			if (groupName != null) {
				if (!groupName.startsWith(companyCode)) {
					logger.error("錯誤 companyCode, input:{}, companyCode:{}", groupName, companyCode);
					return null;
				}
			} else {
				criteria.addRlike("groupName", companyCode);
			}
		}

		if ((roleType == null) && (roleKey == null)) {
			return super.getList(firstResult, maxResults, criteria, sortOrder);
		} else {
			return dao.getListPageableByRole(criteria, sortOrder, firstResult, maxResults, roleType, roleKey);
		}
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.common.service.impl.DomainServiceImpl#getListSize(cc.macloud.core.common.dao.impl.
	 * CommonCriteria)
	 */
	@Override
	public Number getListSize(CommonCriteria criteria) throws CoreException {
		return this.getListSizeByRole(criteria, null, null);

	}

	/*
	 * (non-Javadoc)
	 *
	 * @see
	 * cc.macloud.core.account.service.UserService#getListSizeByRole(cc.macloud.core.common.dao.impl.CommonCriteria
	 * , cc.macloud.core.account.entity.Role.Type, java.lang.String)
	 */
	public Number getListSizeByRole(CommonCriteria criteria, Role.Type roleType, String roleKey) throws CoreException {
		if (StringUtils.isNotBlank(companyCode)) {
			if (criteria == null) {
				criteria = new CommonCriteria();
			}

			String groupName = criteria.getRlike() == null ? null : criteria.getRlike().get("groupName");
			if (groupName != null) {
				if (!groupName.startsWith(companyCode)) {
					logger.error("錯誤 companyCode, input:{}, companyCode:{}", groupName, companyCode);
					return null;
				}
			} else {
				criteria.addRlike("groupName", companyCode);
			}
		}

		if ((roleType == null) && (roleKey == null)) {
			return super.getListSize(criteria);
		} else {
			return dao.getListSizeByRole(criteria, roleType, roleKey);
		}
	}

}
