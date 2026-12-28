# 隐私政策 — HydroLoop (`com.northfield.hydroloop`)

**生效日期：** 2026年12月28日  
**开发者：** Northfield Software LTD (`support@northfieldsoftware.co.uk`)

## 1. 离线优先架构
HydroLoop 默认 100% 离线运行。所有地暖计算、PEX 回路布局、分水器分区及平衡排程均通过 Android Room 和 Preferences DataStore 存储在您的设备本地。HydroLoop **不请求任何敏感运行时权限**（无定位、无联系人、无麦克风、无广泛的存储访问权限）。

## 2. 可选的云同步与身份验证（专业版）
如果您在设置中选择登录 Google 以启用多设备备份：
- 身份验证通过 Google Credential Manager 及 Firebase Authentication（身份平台租户 `hydroloop-kpk3z`）处理。
- 您的水力工程项目备份及首选项严格保存在您私有的 Cloud Firestore（`hydroloop` 数据库）路径下，绝不会与第三方共享或用于广告目的。
- 您可以随时在设置中退出登录或删除已同步的数据。

## 3. 可选的 AI 识图平衡助手（专业版）
当您使用 Android 照片选择器明确选择分水器或平面图照片进行 AI 分区提取时，所选图片与提示词上下文将通过 TLS 传输至 Firebase AI Logic（`gemini-2.5-flash`），仅用于生成您的辐射采暖分区推荐。

## 4. 订阅与付费
应用内订阅和永久买断由 Google Play 结算系统安全处理。Northfield Software LTD 不收集或存储任何信用卡或银行账户信息。

## 5. 联系方式
如有疑问或数据删除请求，请联系：**support@northfieldsoftware.co.uk**
