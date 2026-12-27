/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.service.impl.MenuServiceImplTest
   Module Description   : 測試服務、資料存取與 Web 行為
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.service.impl;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;

import cc.macloud.core.common.dao.ObjectDao;
import cc.macloud.core.common.entity.Menu;

/** 驗證選單複製服務不修改持久化來源物件。 */
public class MenuServiceImplTest {
	private MenuServiceImpl service;
	private ObjectDao<Menu> dao;

	@Before
	@SuppressWarnings("unchecked")
	public void setUp() {
		service = new MenuServiceImpl();
		dao = mock(ObjectDao.class);
		service.setDao(dao);
	}

	@Test
	public void returnsNullForMissingMenu() throws Exception {
		assertNull(service.getClone("missing"));
	}

	@Test
	public void clonesExistingMenu() throws Exception {
		Menu source = new Menu("MENU", "menu");
		source.getOptions();
		when(dao.get("MENU")).thenReturn(source);

		Menu clone = service.getClone("MENU");
		assertNotNull(clone);
		assertNotSame(source, clone);
	}
}
