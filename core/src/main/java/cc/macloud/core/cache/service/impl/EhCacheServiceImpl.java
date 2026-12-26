/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.cache.service.impl.EhCacheServiceImpl
   Module Description   : 快取：服務實作

   Date Created      : 2008/3/14
   Original Author   : jeffma
   Team              :
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.cache.service.impl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cc.macloud.core.cache.exception.CacheException;
import cc.macloud.core.cache.service.CacheService;

/**
 * @author jeffma
 *
 */
@SuppressWarnings("rawtypes")
public class EhCacheServiceImpl implements CacheService {

	/** logger */
	protected Logger logger = LoggerFactory.getLogger(getClass());
	private static final ConcurrentMap<String, ConcurrentMap<String, Object>> CACHE_REGISTRY = new ConcurrentHashMap<>();

	/** cache */
	private final ConcurrentMap<String, Object> cache;
	/** cache name */
	private final String name;

	/** default constructors */
	public EhCacheServiceImpl(String name) {
		this.name = name;
		this.cache = CACHE_REGISTRY.computeIfAbsent(name, key -> new ConcurrentHashMap<>());
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.cache.service.CacheService#destroy()
	 */

	public void destroy() {
		cache.clear();
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.cache.service.CacheService#get(java.lang.String)
	 */

	public Object get(String key) throws CacheException {
		Object value = cache.get(key);
		if (value == null) {
			logger.debug("key: {} need refresh, cache:{}", key, name);
			throw new CacheException("warns.cache.refresh");
		}
		return value;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.cache.service.CacheService#getCache()
	 */

	public Object getCache() {
		return cache;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.cache.service.CacheService#put(java.lang.String, java.lang.Object)
	 */

	public void put(String key, Object value) {
		cache.put(key, value);
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.cache.service.CacheService#remove(java.lang.String)
	 */

	public void remove(String key) {
		cache.remove(key);
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see cc.macloud.core.cache.service.CacheService#update(java.lang.String, java.lang.Object)
	 */

	public void update(String key, Object value) {
		cache.put(key, value);
	}
}
