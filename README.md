# showme

建構基本後台所需管理介面。

- `core` 提供共用功能，例如帳號、郵件、樣板、批次與共用資料存取。
- `cms` 提供內容管理、簡易工作流程、動態表單、版本控管與發佈介面。
- 本專案以 [GNU GPL-3.0](LICENSE) 授權。
- 安全性問題請依 [安全政策](SECURITY.md) 透過 GitHub private vulnerability reporting 回報。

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
│   │   │   └── template/         classpath 文字樣板（account/ 放帳號樣板）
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
│       ├── css/                  網站樣式
│       ├── images/               網站圖片及 TinyMCE、smoothness 元件圖片
│       └── js/                   網站 JavaScript 與實際使用的 TinyMCE 資產
```

- `core/pom.xml` 定義共用 JAR 的 Maven 建置；`cms/pom.xml` 定義 Web WAR 建置並宣告對 `core` 的相依。
- `.gitignore` 定義版本控制排除規則。
- 目前兩個 POM 都將 `src/main/java` 和 `src/test/java` 同時當作 Java 原始碼與資源目錄，並排除 `.java` 檔案作為資源。因此 `conf/`、`template/` 等非 Java 檔案是 classpath 資源，新增同類資源時放在相應目錄並維持此慣例。
- `cms/src/main/java/template/` 是文字樣板資源，不是 Java package；`core` 的 `TextTemplateServiceImpl` 以 classpath `template/` 為預設路徑，依傳入樣板名稱載入並加上 `.txt` 副檔名。支援 `${name}`、`${user.loginId}` 有限屬性路徑，以及 `${html:name}` HTML escaping；不支援任意 method invocation、條件或迴圈；資料庫或檔案內容可直接交給 `formatByStringTemplate`。文字樣板與 JSP 用途不同，不要把 `.txt` 樣板放進 `WebContent/WEB-INF/jsp/`。
- `cms/WebContent` 是 WAR plugin 指定的 Web 根目錄；`WEB-INF` 內的 JSP 不直接公開提供，靜態 CSS、JavaScript、圖片則依既有 Web 資源路徑放置。JSP tag library 使用 `WEB-INF/tld/showme.tld`。

### Package 與訊息 key 命名規範

- Java source 必須位於 `src/main/java`，測試位於對應的 `src/test/java`，目錄逐層對應 package，不使用其他縮寫目錄。
- Java 類別 package 統一以 `cc.macloud.<業務領域 package>.<模組 package>.<實作層 package>` 組織：業務領域 package 是 `core`（共用/核心業務）或 `cms`（content management service）；模組 package 是 `account`、`common`、`content`、`workflow` 等；實作層 package 可為 `entity`、`dao`、`service`、`web`、`impl`。例如 `cc.macloud.cms.content.entity.Content`、`cc.macloud.core.event.entity.BatchEvent`。此處 `core`、`cms` 是 Java package 名稱，不代表 Maven module/project。
- 訊息 key 只取 Java package 的業務領域與模組兩段，省略 base package `cc.macloud` 與 `entity`／`service` 等實作層，再接 domain 物件。例如 `cc.macloud.cms.content.entity.Content` → `msg.cms.content.content.*`，`cc.macloud.cms.content.entity.ContentTemplate` → `msg.cms.content.contentTemplate.*`，`cc.macloud.core.event.entity.BatchEvent` → `errors.core.event.batchEvent.*`。
- Error key 格式為 `errors.<業務領域 package>.<模組 package>.<物件>.<事件>`。例如 `Sidebar` 位於 `cc.macloud.core.account.entity`，對應 `errors.core.account.sidebar.read`。物件使用實際 domain entity 的 lowerCamelCase 名稱；非 entity 的共用能力才使用明確的 service/domain object。事件名稱描述失敗結果或操作，使用 camelCase（例如 `permissionDenied`、`invalidStatus`）。
- UI message key 格式為 `msg.<業務領域>.<模組>.<物件>.<欄位／事件>`。業務領域與模組直接對應 `cc.macloud` 後的 package；物件使用實際 domain entity 的 lowerCamelCase 名稱，欄位後可再延伸狀態值或事件。
- Core common 沒有單一 domain entity 時，系統文字、選項、操作、欄位、選單分別以 `system`、`option`、`action`、`field`、`menu` 作為 service/domain object，使用 `msg.core.common.system.*`、`msg.core.common.option.*`、`msg.core.common.action.*`、`msg.core.common.field.*`、`msg.core.common.menu.*`。帳號欄位使用 `msg.core.account.user.*`。
- 子名稱採 camelCase，例如 `loginId`、`createDate`、`confirmDelete`；不得使用 locale、實作類別名稱或 `web`／`impl` 作為訊息群組。
- Web 訊息資源位於 `WEB-INF/msg/`。bundle 以 `message` 與 `error` 命名；預設語系使用 `<bundle>.properties`，英文使用 `<bundle>_en.properties`，其他語系沿用 `<bundle>_<locale>.properties`。
- Key 規範完成後，properties 與所有 Java/JSP/XML 引用必須同步改名，不保留舊 legacy key 作 fallback。預設與各語系必須有相同 key 與訊息參數 `{0}`、`{1}`。
- 相同 package/object 前綴的項目集中排列，群組之間保留一個空行。Properties 固定為不含 BOM 的 UTF-8，使用可讀原文，不使用 Unicode escape。Spring `messageSource` 的 `defaultEncoding` 維持 `UTF-8`，並以 `MessagePropertiesTest` 驗證。
- `js/` 內含第三方套件及 plugin、theme、skin 等資源。第三方單檔程式以 `套件-版本.min.js` 命名（例如 `jquery-4.1.0.min.js`）；完整套件以 `套件-版本/` 目錄命名（例如 `tinymce-8.12.0/`）。自有程式 `common.js`、`cookie.js`、`form-validation.js` 不帶版本號，隨專案 release 一起管理。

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
cc.macloud.<業務領域>.<模組>.<實作層>
```

- `<業務領域>` 是 `core` 或 `cms`；`<模組>` 是業務領域內的功能模組，例如 `account`、`content` 或 `common`。此處 `core`、`cms` 是 Java package 名稱，不代表 Maven module/project。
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
| 文字樣板 | 放在 `cms/src/main/java/template/` 下，呼叫端以相對 `template/` 的樣板名稱載入，檔案以 `.txt` 結尾；帳號樣板沿用 `<領域>/<類別>.<用途>.txt` 格式。 | `account/User.sidebar.txt` |
| 設定／訊息資源 | 使用能表達用途的名稱，沿用既有 XML、properties 與語系後綴格式；一般設定 key 依用途分組，Web UI 與 error key 則遵守本文件的 package/object 命名規則，並將資料來源設定與 Hibernate 專屬設定分開。 | `datasource.test.jdbcurl`、`hibernate.dialect`、`applicationContext.xml`、`message_en.properties` |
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

- 檔案開頭不保留 `Date Created`、`Original Author`、`Team`、`MODIFICATION HISTORY`、`Date Modified`、`Modified by` 欄位；檔案變更與作者追蹤以 Git history / blame 為準。
- 所有文字檔案統一使用 UTF-8 編碼，預設不使用 BOM；禁止使用 Big5、ANSI 或其他區域編碼，避免不同編輯器產生亂碼或無法合併的換行／編碼差異。
- Java、JSP、XML 與 Maven POM 的縮排使用 tab，每一層一個 tab；tab 顯示寬度統一為 4 欄，不混用空白與 tab 作為縮排。
- 不留下行尾空白，檔案以換行字元結尾；延續行依所屬區塊縮排，避免為了對齊而混用空白。
- 每個 class／interface 都應有類別 Javadoc，使用繁體中文或英文簡述責任；檔案標頭的 `Module Description` 也不可留白，說明模組或類別用途。
- public／protected 方法及建構子應有方法 Javadoc，說明用途與重要前置條件；適用時以 `@param`、`@return`、`@throws` 說明參數、結果與例外。明確且無額外行為的 trivial getter/setter 不需重複描述。
- method 傳入 `boolean` 型別的參數名稱應以 `is` 開頭，例如 `isSendEmail`、`isEnabled`；既有 API 若需改名，先評估呼叫端與相容性影響。
- commit message 使用繁體中文；Javadoc 可使用繁體中文或英文。行內註解以繁體中文解釋不明顯的原因或限制，不重述程式碼；Java/API 名稱、標準標頭欄位名稱及必要的專有名詞維持原文。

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
- 系統首次啟動時，缺少 `SYSTEM_USER`、`SYSTEM_ADM`、系統群組、系統管理角色、基本 Sidebar、`PUBLISH_DIRECT` 工作流程與 `COMP_ANNOUNCE` 樣板時會自動初始化；既有資料不覆蓋。預設 `admin` 帳號不存在時會產生 12 碼隨機密碼，僅於建立當次輸出至 log，且首次登入必須變更密碼；部署人員須取得並安全保管該值。測試用 group、user、menu 等資料不屬於 production defaults。
- 認證與授權由 Spring Security 及專案既有權限模型共同處理；新增或調整端點時，需檢查匿名存取、角色／功能權限與 CSRF 行為。
- 會改變伺服器狀態的操作使用適當的非安全 HTTP 方法，並維持伺服器端授權與輸入驗證；不能只依賴頁面是否顯示操作按鈕。
- 共用日誌、錯誤處理、快取及郵件等能力依現有共用服務抽象使用；避免在 Web 層重複建立平行實作。

### Contract-first / TDD 與測試分層

所有功能、缺陷修復與行為調整預設採 contract-first / TDD：先確認輸入、輸出、狀態轉換、錯誤條件、交易、權限、資源與 IoC contract，先建立會失敗的 contract test 並確認失敗，再以最小 production code 實作；測試通過後才可重構。純文件、格式化或無法合理自動化的變更可例外，但須在變更摘要說明原因。

Unit test 以 `service`、`dao`、`utils` 與 `controller` 為主要目標；測試 package 對應被測程式 package，類名以 `Test` 結尾。每個變更至少執行 focused test，完成前執行 root `mvn clean verify` 與 aggregate JaCoCo；coverage 是回饋訊號，不以只提升百分比取代 contract correctness。

- **Service**：驗證業務規則、流程協調、狀態轉換、快取、權限與錯誤處理。可 mock SMTP、Scheduler、遠端服務與難以隔離的外部邊界，不依賴網路；DAO、JPA、IoC 與 module classpath 的 coupling 應以 H2 integration/contract test 驗證，避免只驗證 mock call。
- **DAO**：驗證 Criteria/HQL、CRUD、分頁、排序、null 條件及交易 rollback。預設使用測試用 H2；PostgreSQL、MySQL 與 SQL Server 設定保留供相容驗證，但不要求每次 unit test 同時連線。
- **Utils**：只測自有、容易出錯或安全敏感的轉換、解析與檔案邏輯；不追求第三方函式庫自身方法的覆蓋率。
- **Controller**：驗證輸入綁定、參數與權限檢查、service delegation、錯誤與 redirect/view 選擇；使用 mock request/response 與 service，避免啟動完整 Web 容器。JSP render、Servlet container 與 Spring wiring 不列入 unit test。
- **Integration test**：需要驗證 Spring、JPA、交易、多 service 協作、IoC wiring 或 module classpath resource 時，沿用 `CoreServiceTest`、`CmsServiceTest` 與測試 H2 設定，結果不可替代 service／DAO／controller unit test。
- **Mock 與 integration 配對**：Unit test 使用 mock service/component 時，需為被 mock 的依賴補對應 service integration/contract test；controller service mock 必須另有 service 層測試；template、IoC、resource 等 coupling 必須在資源所屬 Maven project 驗證，不能只 mock 呼叫路徑。
- **Contract 同步**：公開行為、service interface、設定、i18n、template/resource 或錯誤條件異動時，先更新相應 contract test；多 service、JPA、交易或 classpath coupling 不只驗證 mock call。
- **非主要目標**：trivial getter/setter、單純代理方法、Spring wiring 與 JSP 不因追求 coverage 數字而加入低價值測試。
- 每個測試必須包含明確 assertion；不得留下空測試、只呼叫方法或忽略例外。新功能與修正行為應至少補一個集中於上述三層的測試。

根 `pom.xml` 將 `core` 與 `cms` 納入同一 Maven reactor；各專案收集 JaCoCo execution data，最後由根 aggregator 合併 class、source 與 execution data。執行：

```powershell
mvn clean verify
```

統一報告位於 `target/site/jacoco-aggregate/index.html`；不需要分別閱讀 `core` 與 `cms` 報告。評估時同時檢視 instruction、branch 與 line coverage，並優先處理 service、DAO、utils 與 controller 的重要未覆蓋分支。不設定硬性 coverage gate，避免只為百分比建立低價值測試。

### 後續修改與升級規範

1. 維持 `core` JAR / `cms` WAR 與 Controller → Service → DAO/Repository → JPA 的責任邊界；若需求確實需要調整，先說明理由、影響及遷移路徑。
2. 新功能優先沿用既有模組、設定與測試慣例，並遵守 `cc.macloud.<業務領域>.<模組>.<實作層>` 套件命名。跨模組依賴須由 `cms` 明確依賴 `core`，不要讓共用模組反向依賴 CMS。
3. 新增頁面時使用白名單 view name、既有 JSP 主版與 include 慣例；不得以任意請求值組合 JSP 檔案路徑。
4. 升級 Spring、Spring Security、Hibernate 或 Jakarta API 時，視為相容性遷移：一併檢查 XML namespace/schema、Servlet/JSP descriptor、第三方整合、容器需求，以及 `core`、`cms` 兩個專案及其模組的測試與建置結果。不得只更新版本號就宣告遷移完成。
5. 新增或更新依賴時，Java／Maven 與內嵌 JavaScript／CSS 資產都必須納入版本、維護狀態及安全公告檢查；不得只檢查 POM。確認其相容性，避免引入已停止維護或功能重疊的套件。前端資產需先確認實際被 JSP 載入、支援瀏覽器範圍及升級後 API 相容性；未使用的舊資產可分階段移除，但不得在未評估時直接覆蓋。升級結果需以可重現的建置、測試與部署驗證支持。
6. 修正安全敏感行為時，同步檢查伺服器端授權、CSRF、輸出編碼／清理與 HTTP 方法語意，並為新增或修正的行為補上聚焦測試。
7. 若程式現況、部署需求或已確認決策與本文不同，先更新架構決策與本文，再依決策實作；本文是共同約束，不代表尚未建置或部署驗證的遷移已完成。

如果有興趣歡迎找我哈啦 email: jeff@ma7.in
