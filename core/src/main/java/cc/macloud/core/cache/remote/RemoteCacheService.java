/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.cache.remote.RemoteCacheService
   Module Description   : 快取：遠端快取服務介面

   Date Created      : 2010/7/30
   Original Author   : jeffma
   Team              :
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.cache.remote;

import jakarta.jws.WebService;

import cc.macloud.core.common.exception.CoreException;

/**
 * @author jeffma
 *
 */
@WebService(serviceName = "remoteCacheService")
public interface RemoteCacheService {

	public boolean clean(String cache) throws CoreException;
}
