# 氢阅读 (HydroRead)

一款专注于**纯文本阅读体验**的原生 Android 开源阅读器。

采用纯原生 Jetpack Compose 打造 HyperOS 4 家族化视觉与交互体验，零第三方 UI 框架、零遥测、零广告，聚焦干净克制的长文本沉浸阅读。

- **当前版本**：`v1.0.2`
- **应用包名**：`io.hydroread.app`（Debug：`io.hydroread.app.debug`）
- **系统要求**：Android 8.0（API 26）及以上，正式版提供 `arm64-v8a`（64 位）安装包
- **下载正式版**：前往 [GitHub Releases](https://github.com/echeao/hydroread/releases) 获取最新签名 APK 与 `SHA256SUMS.txt`

---

## 核心特性

### 1. 纯净视觉与 HyperOS 4 家族设计
- **零第三方 UI 框架**：全部界面基于 Jetpack Compose 原生构建，具备 G2 平滑圆角、物理弹簧动效、X 轴线性马达触感与原生毛玻璃材质。
- **8 套浅色主题 + OLED 纯黑暗色**：默认「暖纸素笺」，暗色模式锁定 `#000000` 纯黑画布与温润深炭分层。
- **3-Tab 悬浮导航**：底部「书架 / 发现 / 我的」毛玻璃胶囊 Dock + 右侧独立全局搜书圆钮；书架顶部集成「继续阅读」微岛与今日阅读时长。

### 2. 为长文本而生的阅读器
- **8 套日夜成对精调内置纸感背景**：暖纸素笺、静谧纯白（夜间真 OLED 纯黑）、古卷羊皮、青竹护眼、暮云青灰、陶土暖杏、苍苔墨绿、月白宣纸，兼顾长时间阅读舒适度与高对比度。
- **极简 3-Tab 阅读设置浮岛**：「外观 / 排版 / 偏好」同容器原地平滑切换，常用翻页方式一键胶囊直选，低频菜单定制收纳于折叠区，随时实时预览正文变化。
- **丰富排版与翻页**：支持自定义字体、行距/段距/边距、简繁转换、替换净化规则及多种翻页动画（覆盖 / 滑动 / 仿真 / 滚动等）。

### 3. 完整本地与书源生态
- **本地与网络书源**：支持本地 TXT / EPUB 导入，完整兼容 Rhino JS、CSS、XPath、正则书源与 RSS 订阅规则（RSS 收纳为二级入口，保持主界面克制）。
- **朗读与跨端同步**：支持本地 TTS / HttpTTS 朗读、WebDAV 云备份同步与局域网 Web 管理服务。
- **零遥测与隐私保护**：无内置统计、广告或崩溃上报 SDK，阅读数据完全掌握在本地设备。

---

## 从源码构建

### 环境要求
- JDK 21
- Android SDK Platform 37 / Build-Tools 37（`compileSdk = 37`，`compileSdkMinor = 2`）
- Node.js 22 + pnpm 9（仅在修改 `modules/web` 前端时需要）

### 常用命令

```powershell
# 编译并打包 Debug 测试包
.\gradlew.bat :app:assembleAppDebug

# 编译并打包 Release 正式包（开启 R8 与资源压缩）
.\gradlew.bat :app:assembleAppRelease

# 运行单元测试、Lint 与架构边界检查
.\gradlew.bat testAppDebugUnitTest lintAppDebug verifyConfigArchitecture --no-configuration-cache
```

### CI 自动发版

推送语义化版本标签（如 `v1.0.0`）即可自动触发 [Release APK](.github/workflows/release.yml) 工作流：
- 强制使用仓库签名 Secrets 构建已签名 `arm64-v8a` 正式版 APK；
- 自动校验签名证书与 `SHA256SUMS.txt` 并发布至 GitHub Releases；
- 发版后自动清理 GitHub Actions 历史缓存与多余测试产物。

---

## 许可证与声明

- 本项目遵循 [GNU General Public License v3.0](LICENSE) 开源许可协议发布。
- 本软件为本地化纯文本阅读与用户自定义规则解析工具，**默认不内置任何第三方书籍内容、书源或订阅规则**，不提供任何内容托管或分发服务。用户自行导入或使用的第三方规则及其访问行为由用户自行负责，并请遵守所在地法律法规与知识产权规范。
- 反馈问题与建议请前往 [GitHub Issues](https://github.com/echeao/hydroread/issues)。
