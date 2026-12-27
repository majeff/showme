/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.cache.exception.CacheException
   Module Description   : 快取：例外類別
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.cache.exception;

/**
 * @author jeffma
 *
 */
public class CacheException extends Exception {

	/** serialVersionUID */
	private static final long serialVersionUID = -1922818869703224814L;

	/** default constructors */
	public CacheException() {
		super();
	}

	/** default constructors */
	public CacheException(String key) {
		super(key);
	}

	/** default constructors */
	public CacheException(String key, Throwable e) {
		super(key, e);
	}
}
