# showme

建構基本後台所需管理介面。

- `core` 提供共用功能，例如帳號、郵件、樣板、批次與共用資料存取。
- `cms` 提供內容管理、簡易工作流程、動態表單、版本控管與發佈介面。

## 架構草案

本文件描述目前理解的架構方向，作為後續修改的共同約束。若實際程式與本文不一致，先確認差異與遷移方案，再修改程式或更新本文；不要默默引入另一套架構。

### 專案與部署

以 Maven 管理 `core` 與 `cms` 兩個專案，保留共用函式庫與 Web 應用程式分離：

```text
core/   共用 Java 專案，產出 JAR
cms/    CMS Web 專案，產出 WAR，依賴 core
```

- `core` 專案不承擔 CMS 頁面或 Web 部署責任；共用能力放在此專案，供 `cms` 專案使用。
- `cms` 負責 Web 入口、CMS 業務流程、頁面與部署描述檔。
- 維持既有 Spring MVC 與 XML 為主的設定方式；除非另行討論，不改成 Spring Boot 或合併專案。
- 編譯目標目前由 Maven 設為 Java 25。Servlet/JSP API 由部署容器提供；部署環境需與實際選用的 Jakarta Servlet/JSP API 世代相容。

### 目錄用途

```text
showme/
├── .gitignore                    Git 忽略規則
├── README.md                     專案說明、架構與目錄／命名規則
├── core/                         共用 Java 函式庫，打包為 JAR
│   ├── pom.xml                   core 的 Maven 建置與相依設定
│   └── src/
│       ├── main/java/
│       │   ├── cc/macloud/core/  共用 account、cache、common、event、logger、message 功能
│       │   ├── cc/macloud/cms/   CMS content、workflow 領域模型與服務
│       │   └── conf/            classpath Spring 設定（applicationContext-core/cms.xml）
│       └── test/java/
│           ├── cc/macloud/       core 的 Java 測試
│           └── conf/            測試用 Spring 設定與 properties
├── cms/                          CMS Web 應用程式，打包為 WAR 並依賴 core
│   ├── pom.xml                   cms 的 Maven 建置與相依設定
│   ├── src/
│   │   ├── main/java/
│   │   │   ├── cc/macloud/       CMS controller、Web 共用元件與 endpoint
│   │   │   └── velocity/         classpath Velocity 樣板（account/ 放帳號樣板）
│   │   └── test/java/
│   │       ├── cc/macloud/       cms 的 Java 測試
│   │       └── conf/             測試用 Spring 設定與 properties
│   └── WebContent/               WAR 的 Web 根目錄（由 war plugin 指定）
│       ├── META-INF/             Web 封裝中繼資料
│       ├── WEB-INF/
│       │   ├── appServlet-servlet.xml、web.xml  Spring MVC 與 Servlet 設定
│       │   ├── conf/             Spring Security、應用程式與驗證設定
│       │   ├── jsp/              JSP：account、content、index、layout/include
│       │   ├── msg/              預設／英文訊息與錯誤訊息 properties
│       │   ├── tags/common/      可重用 JSP tag 檔案
│       │   └── tld/              JSP tag library 描述檔
│       ├── css/                  網站樣式與 tiny_mce 編輯器樣式
│       ├── images/               網站圖片及 TinyMCE、smoothness 元件圖片
│       └── js/                   網站 JavaScript 與實際使用的 TinyMCE 資產
```

- `core/pom.xml` 定義共用 JAR 的 Maven 建置；`cms/pom.xml` 定義 Web WAR 建置並宣告對 `core` 的相依。
- `.gitignore` 定義版本控制排除規則。
- Java package 目錄位於 `src/main/java` 之下，依 package 名稱逐層排列；測試 package 原則上在 `src/test/java` 對應相同路徑。
- 目前兩個 POM 都將 `src/main/java` 和 `src/test/java` 同時當作 Java 原始碼與資源目錄，並排除 `.java` 檔案作為資源。因此 `conf/`、`velocity/` 等非 Java 檔案是 classpath 資源，新增同類資源時放在相應目錄並維持此慣例。
- `cms/src/main/java/velocity/` 是 Velocity 樣板資源，不是 Java package；`core` 的 `VelocityServiceImpl` 以 classpath `velocity/` 為預設路徑，依傳入樣板名稱載入並加上 `.vm` 副檔名。`velocity/account/` 放帳號相關樣板（例如 `User.sidebar.vm`），根目錄的 `VM_global_library.vm` 是共用樣板資源；Velocity 與 JSP 用途不同，不要把 `.vm` 樣板放進 `WebContent/WEB-INF/jsp/`。
- `cms/WebContent` 是 WAR plugin 指定的 Web 根目錄；`WEB-INF` 內的 JSP 不直接公開提供，靜態 CSS、JavaScript、圖片則依既有 Web 資源路徑放置。
- `js/` 內含多個既有前端編輯器及其 plugin、theme、language、skin 等資源子目錄；維護或更新第三方元件時保留其相對目錄與檔名，新增自有程式才使用本專案的命名規則。

### 目前功能模組

以下依目前 Java package 與來源檔案整理。這些是各專案內的功能模組。

#### `core` 專案（JAR）

| 功能模組 | 職責 |
|---|---|
| `account` | 使用者、群組、角色、權限與側邊選單等帳號及授權模型、服務與資料存取。 |
| `cache` | 快取服務抽象、Ehcache 實作及遠端快取相關能力。 |
| `common` | 共用 Entity/DAO/Service 基礎、例外、工具、轉換器、樣板與通用批次支援。 |
| `event` | 批次事件與明細模型、事件服務及批次執行工作。 |
| `logger` | 共用記錄功能與記錄用註記。 |
| `message` | 郵件模型與服務，以及寄送郵件的批次工作。 |
| `cms.content` | CMS 內容、分類、內容元素與樣板模型及其服務。 |
| `cms.workflow` | 工作流程、節點與動作模型及工作流程服務。 |

#### `cms` 專案（WAR）

| 功能模組 | 職責 |
|---|---|
| `cms.content.web` | 內容、分類與內容樣板的 Web controller；頁面位於 `WEB-INF/jsp/content`。 |
| `cms.core.web` | 首頁、CMS view resolver，以及 CMS Web 呈現所需的共用功能。 |
| `core.account.web` | 帳號管理相關 Web controller；頁面位於 `WEB-INF/jsp/account`。 |
| `core.common.web` | 共用 Web 支援，例如共用 action 基底與遠端快取端點。 |
| JSP layout 與 include | 共用主版、登入頁及頁面片段，集中於 `WEB-INF/jsp/layout`。 |

目前 CMS 的內容／工作流程 Entity 與 Service 位於 `core` 專案的 `cc.macloud.cms.*` package；內容管理 controller 與頁面則位於 `cms` 專案。新增或搬移這些功能前，需先確認是否要延續此分布，避免造成模組依賴反轉或功能重複。

### 請求與資料流

```text
HTTP request
  -> Spring MVC Controller（`cms`）
  -> Service（業務規則與流程協調）
  -> DAO / Repository（資料存取）
  -> JPA / Hibernate
  -> relational database

Controller -> logical view name -> view resolver -> JSP（`cms/WebContent/WEB-INF/jsp`）
```

- Controller 負責處理 Web 請求、驗證輸入、呼叫 Service，並回傳明確的結果或邏輯 view name；不在 Controller 中直接撰寫資料庫操作。
- Service 負責可重用的業務規則與交易邊界；DAO/Repository 封裝持久層操作。
- Entity 與持久層模型維持在 `core` 共用模組可支援的範圍；頁面呈現與 HTTP 專屬行為留在 `cms` 專案。
- JSP 位於 `WEB-INF` 下，透過伺服器端 view resolver 呈現，不作為可直接公開存取的頁面。

### Java 套件命名

Java package 採用以下格式：

```text
cc.macloud.[專案].[模組].[dao|entity|service|utils|web]
```

- `[專案]` 表示所屬專案，例如 `core` 或 `cms`；`[模組]` 表示專案內的功能模組，例如 `account`、`content` 或 `common`。
- 最後一段依程式責任使用 `dao`、`entity`、`service`、`utils` 或 `web`，不要把不同層的職責混放在同一套件。
- 例如：`cc.macloud.core.account.entity`、`cc.macloud.cms.content.web`、`cc.macloud.core.common.utils`。
- 新增類別時依其責任選擇套件；既有類別若需移動套件，需同步更新引用、設定與測試，不因整理命名而擴大修改範圍。

### 檔案命名規則

| 檔案類型 | 命名方式 | 例子 |
|---|---|---|
| Java package | 全小寫，與 `src/main/java` 下的目錄階層一致。 | `cc.macloud.core.account.service` |
| Java 類別／介面 | UpperCamelCase；依責任使用既有語意後綴。Service 介面以 `Service` 結尾，實作類別放在 `impl` 子 package 並以 `Impl` 結尾。 | `UserService.java`、`UserServiceImpl.java` |
| Web handler | 依既有 Web 命名，頁面 action 類別以 `Action` 結尾；REST endpoint 依其 Spring MVC 類型與用途命名。 | `ContentAction.java`、`RemoteCacheRestController.java` |
| Java 測試 | 測試類別使用 UpperCamelCase，驗證特定類別或行為時以 `Test` 結尾；測試 package 對應被測程式 package。 | `ContentHtmlSanitizerTest.java` |
| Maven 建置描述 | 各 Maven 專案的建置描述檔統一命名為 `pom.xml`。 | `core/pom.xml`、`cms/pom.xml` |
| JSP 頁面 | 依功能領域放在 `WEB-INF/jsp/<領域>/`；頁面名稱採既有 lowerCamelCase，layout/include 則依目前檔名慣例使用底線分隔。 | `contentEdit.jsp`、`layout/include/main_head.jsp` |
| Velocity 樣板 | 放在 `cms/src/main/java/velocity/` 下，呼叫端以相對 `velocity/` 的樣板名稱載入，檔案以 `.vm` 結尾；帳號樣板沿用 `<領域>/<類別>.<用途>.vm` 格式。 | `account/User.sidebar.vm` |
| 設定／訊息資源 | 使用能表達用途的名稱，沿用既有 XML、properties 與語系後綴格式；properties key 採「模組.用途或變數=值」格式，並將資料來源設定與 Hibernate 專屬設定分開。 | `datasource.test.jdbcurl`、`hibernate.dialect`、`applicationContext.xml`、`message_en.properties` |
| 靜態資源 | 依資源類型放入 `css/`、`js/` 或 `images/`；新增自有檔案用能描述功能的名稱，第三方套件資源則保留其原有檔名與目錄結構。 | `style.css`、`common.js` |

新檔案應先按責任放進對應目錄，再依表格採用一致命名；若既有元件或第三方套件有必要的專屬格式，優先維持該格式，不為統一檔名而改動外部資源或無關檔案。

### 原始碼標頭、註解與排版

新增或修改的 Java 檔案在 `package` 宣告前使用以下標頭；模組名稱填完整 package 與類別名稱，模組說明及一般註解使用繁體中文。原作者與建立日期沿用已知資訊，不確定時留白，不臆填。

```java
/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.account.entity.User
   Module Description   : 模組用途說明
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
```

- 不保留 `MODIFICATION HISTORY` 區塊；檔案變更與作者追蹤以 Git history / blame 為準。
- 所有文字檔案統一使用 UTF-8 編碼，預設不使用 BOM；禁止使用 Big5、ANSI 或其他區域編碼，避免不同編輯器產生亂碼或無法合併的換行／編碼差異。
- Java、JSP、XML、Velocity 與 Maven POM 的縮排使用 tab，每一層一個 tab；tab 顯示寬度統一為 4 欄，不混用空白與 tab 作為縮排。
- 不留下行尾空白，檔案以換行字元結尾；延續行依所屬區塊縮排，避免為了對齊而混用空白。
- 每個 class／interface 都應有類別 Javadoc，使用繁體中文簡述責任；檔案標頭的 `Module Description` 也不可留白，說明模組或類別用途。
- public／protected 方法及建構子應有方法 Javadoc，說明用途與重要前置條件；適用時以 `@param`、`@return`、`@throws` 說明參數、結果與例外。明確且無額外行為的 trivial getter/setter 不需重複描述。
- 行內註解以繁體中文解釋不明顯的原因或限制，不重述程式碼；Java/API 名稱、標準標頭欄位名稱及必要的專有名詞維持原文。

```java
/**
 * 依識別碼載入 CMS 內容。
 *
 * @param contentId 內容識別碼
 * @return 找到的 CMS 內容
 */
public Content findContent(String contentId) {
	// 保留發佈狀態所需的既有排序。
	return contentDao.findById(contentId);
}
```

### View 與頁面配置

- Controller 回傳邏輯名稱，不自行拼接 JSP 路徑。
- `CmsViewResolver` 以明確的 view-name 白名單對應頁面 JSP；新增、改名或移除頁面時，需同步更新該對應與相關測試。
- 一般內容頁由共用主版及頁面 JSP 組合；登入與錯誤頁依目前 resolver 的專用處理方式呈現。
- JSP 負責呈現，不承載業務規則或資料存取。輸出使用適當的 HTML escaping；確實需要呈現使用者提供的富文字時，須經明確的允許清單清理。

### 設定與橫切關注點

- Spring MVC、應用程式、資料來源與 Spring Security 設定集中於 `cms/WebContent/WEB-INF` 下的設定檔；環境差異透過外部化設定管理，不將機密值提交至版本庫。正式資料庫帳號與密碼必須由部署環境提供或覆寫，版控內只保留空值與註解。
- 認證與授權由 Spring Security 及專案既有權限模型共同處理；新增或調整端點時，需檢查匿名存取、角色／功能權限與 CSRF 行為。
- 會改變伺服器狀態的操作使用適當的非安全 HTTP 方法，並維持伺服器端授權與輸入驗證；不能只依賴頁面是否顯示操作按鈕。
- 共用日誌、錯誤處理、快取及郵件等能力依現有共用服務抽象使用；避免在 Web 層重複建立平行實作。

### 後續修改與升級規範

1. 維持 `core` JAR / `cms` WAR 與 Controller → Service → DAO/Repository → JPA 的責任邊界；若需求確實需要調整，先說明理由、影響及遷移路徑。
2. 新功能優先沿用既有模組、設定與測試慣例，並遵守 `cc.macloud.[專案].[模組].[dao|entity|service|utils|web]` 套件命名。跨模組依賴須由 `cms` 明確依賴 `core`，不要讓共用模組反向依賴 CMS。
3. 新增頁面時使用白名單 view name、既有 JSP 主版與 include 慣例；不得以任意請求值組合 JSP 檔案路徑。
4. 升級 Spring、Spring Security、Hibernate 或 Jakarta API 時，視為相容性遷移：一併檢查 XML namespace/schema、Servlet/JSP descriptor、第三方整合、容器需求，以及 `core`、`cms` 兩個專案及其模組的測試與建置結果。不得只更新版本號就宣告遷移完成。
5. 新增或更新依賴時，Java／Maven 與內嵌 JavaScript／CSS 資產都必須納入版本、維護狀態及安全公告檢查；不得只檢查 POM。確認其相容性，避免引入已停止維護或功能重疊的套件。前端資產需先確認實際被 JSP 載入、支援瀏覽器範圍及升級後 API 相容性；未使用的舊資產可分階段移除，但不得在未評估時直接覆蓋。升級結果需以可重現的建置、測試與部署驗證支持。
6. 修正安全敏感行為時，同步檢查伺服器端授權、CSRF、輸出編碼／清理與 HTTP 方法語意，並為新增或修正的行為補上聚焦測試。
7. 若程式現況、部署需求或已確認決策與本文不同，先更新架構決策與本文，再依決策實作；本文是共同約束，不代表尚未建置或部署驗證的遷移已完成。

### 目前第三方版本盤點

| 類型 | 元件 | 目前版本 | 狀態／後續檢查 |
|---|---|---|---|
| Maven | Spring / Spring Security / Hibernate | 7.1.1 / 7.2.1 / 7.4.18.Final | 以 Java 25、H2 JPA 測試驗證；後續升級仍需整組檢查相容性。 |
| 前端 | jQuery / jQuery UI | 1.7.2 / 1.8.20 | 舊版且被主版頁面載入；升級必須驗證 TinyMCE、datetimepicker、cookie 與既有頁面 API。 |
| 前端 | TinyMCE | 3.5.2 | 舊版且被富文字欄位使用；需規劃至現行支援版本並保留插件／設定遷移。 |
| 前端 | jQuery Timepicker Addon | 0.9.9 | 舊版且被日期時間欄位使用；升級需與 jQuery UI 整體評估。 |
| 前端 | 原生 Cookie 工具 | 專案內實作 | 已移除未標示版本的 jquery.cookie；使用 `CmsCookie` 限定讀寫選單偏好，並設定 `SameSite=Lax`，HTTPS 加入 `Secure`。 |
| 前端 | WYMeditor / htmlbox | 已移除 | 確認無 JSP 或應用程式引用後移除，保留實際使用的 TinyMCE。 |

如果有興趣歡迎找我哈啦 email: jeff@ma7.in
