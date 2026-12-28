# プライバシーポリシー — HydroLoop (`com.northfield.hydroloop`)

**発効日:** 2026年12月28日  
**開発者:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)

## 1. オフラインファーストアーキテクチャ
HydroLoopはデフォルトで100%オフラインで動作します。すべての床暖房計算、PEXループレイアウト、ヘニホルドゾーン、およびバランシングスケジュールは、Android RoomおよびPreferences DataStoreを使用してデバイス上にローカルに保存されます。HydroLoopは**機密ランタイム権限を一切要求しません**（位置情報、連絡先、マイク、広範なストレージアクセスはありません）。

## 2. オプションのクラウド同期と認証（プロ）
マルチデバイスバックアップを有効にするために設定でGoogleにオプショナルでサインインする場合：
- 認証はGoogle Credential ManagerおよびFirebase Authentication（アイデンティティプラットフォームテナント `hydroloop-kpk3z`）を通じて処理されます。
- 水力ジョブのバックアップと設定は、プライベートユーザーパスのCloud Firestore（`hydroloop`データベース）の下に厳重に保存され、サードパーティと共有されたり、広告に使用されたりすることはありません。
- 設定からいつでもサインアウトするか、同期されたデータを削除することができます。

## 3. オプションのAI写真・バランスアシスタント（プロ）
AIゾーン抽出のためにAndroidフォトピッカーを使用してヘニホルドまたはフロアプランの写真を選択すると、選択した画像とプロンプトコンテキストがTLS経由でFirebase AI Logic（`gemini-2.5-flash`）に送信され、放射ゾーンの推奨事項のみが生成されます。

## 4. サブスクリプションと決済
アプリ内サブスクリプションおよびライフタイムアンロックは、Google Play Billingによって安全に処理されます。Northfield Software LTDは、クレジットカードや銀行口座情報を収集または保存しません。

## 5. 連絡先
質問またはデータ削除のリクエスト: **support@northfieldsoftware.co.uk**
