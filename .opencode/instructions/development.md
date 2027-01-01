# OpenCode 專案底層開發準則

## Contract-first / TDD

任何功能、缺陷修復或行為調整，都以 contract-first 與 TDD 為預設開發方式；只有純文件、格式化或無法合理自動化的少數變更可例外，且須在變更摘要說明原因。

1. 先確認 contract，再修改 production code：明確需求的輸入、輸出、狀態轉換、錯誤條件、交易、權限、資源路徑、MIME type、IoC wiring 與相容性。既有公開行為沒有 contract 文件時，以現有 service 介面、測試、README 與呼叫端作為基準，並先建立對應測試。
2. 先寫會失敗的 contract test：至少一個測試必須直接描述預期行為與失敗模式，再執行 focused test 確認它因缺少實作或現有缺陷而失敗。禁止先改 production code 再事後補測試。
3. 依測試驅動最小實作：只完成讓 contract 通過所需的行為，不為提高 coverage 增加低價值 getter/setter、代理或第三方函式庫測試。
4. 分層驗證真實 coupling：DAO、JPA、交易、Spring IoC、module classpath、template/resource 與多 service 協作優先使用真實 H2 Spring context；controller/service unit test 可 mock 外部或適當服務邊界，但被 mock 的依賴必須有對應 integration/contract test。
5. 先重構再擴展：測試通過後才可整理重複與命名，重構必須維持相同 contract；不以測試數量或 coverage 百分比取代行為正確性。
6. 每個變更至少執行 focused test；完成前執行 root `mvn clean verify` 與 aggregate JaCoCo。若因環境無法執行，必須明確回報未驗證項目，不可宣告完成。
7. Contract 改變時同步更新 service interface、README、設定、i18n、template/resource 與對應 integration/contract test；不得只改單一實作或測試。
8. 修正外部邊界時：FTP/SMTP 不連真實外部網路，transport 使用 mock；HTTP 與其他可控 I/O 優先使用 localhost 或臨時資源驗證。

## 完成條件

- failing-first 測試或等價的可重現失敗證據已確認。
- focused test 與 root `mvn clean verify` 通過。
- mock dependency 有對應 integration/contract coverage。
- README、properties、i18n、template、source reference 有 parity 時已同步更新。
- 不提交 `TODO.md`、`target/`、JaCoCo artifact 或其他本地追蹤檔。
- commit message 使用繁體中文；未經使用者要求不得建立 PR、tag，亦不得移除 `1.0.5-SNAPSHOT`。
