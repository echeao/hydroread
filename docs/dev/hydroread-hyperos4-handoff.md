# 「氢阅读 (HydroRead)」HyperOS 4 家族化二次开发 · 阶段交接文档

> **交接节点**：2026-12-20。阶段 1（剥离漫画栈与卸载旧界面依赖）、阶段 2（重建纯原生 HyperOS 4 家族主题与基础组件）、阶段 3（3-Tab 导航与 RSS 收拢）与阶段 4（界面几何精修）主体已落地；阶段 5 已完成图标与文档同步，**剩余全量单测复跑、模拟器实屏验收与质量报告**。Release / Debug 打包均已通过编译与签名门禁。

---

## 一、 产品定案总纲（用户已拍板）

1. **品牌与包名**：
   - 应用名：**氢阅读**（中文简：`氢阅读`，中文繁：`氫閱讀`，英文：`HydroRead`）。
   - Android `applicationId`：**`io.hydroread.app`**（Debug 自动带 `.debug` 后缀）；代码 `namespace` 保持 **`io.legado.app`** 不变。
2. **纯文字阅读器单包定位**：
   - 彻底砍掉漫画阅读、漫画本地/云端 AI 翻译引擎与 `core` / `comic` 双包维度，合并为单一 `app` 变体（`appDebug` / `appRelease` / `appNoR8`）。
   - 保留完整文本书源生态（`:modules:rhino`、`jsoup 1.16.2`、`hutool-crypto 5.8.22`）、文本阅读器渲染岛（`ui/book/read`、`feature/reader`）、朗读（TTS/HttpTTS）、WebDAV 同步与局域网 Ktor `WebService`。
3. **导航架构与 RSS 收拢**：
   - 一级底部导航定为 **3 Tab（`书架` · `发现` · `我的`）+ 右侧独立 `56.dp` 全局搜书圆钮**（HyperOS 4 范式 A 悬浮毛玻璃胶囊 Dock）。
   - 废除独立 `Home` / `Homepage` 一级 Tab，将「最近在读续读卡 + 今日阅读时长」融进书架顶部微岛。
   - **收拢 RSS**：保留完整订阅阅读能力，移出底部 Dock 改为二级推入路由（从「发现」顶栏右侧胶囊与「我的」双入口直达）。
4. **纯正 HyperOS 4 家族视觉（不保留墨水屏、零第三方 UI 依赖）**：
   - **不保留全局墨水屏模式**（仅保留阅读器正文内部排版纸张背景）。
   - 彻底移除 `miuix`、`mochi`、`coui`、`oxygenx`、`haze`、`backdrop`、`capsule`、`material-kolor` 与 12 套旧二次元配色/全局外壳背景图。
   - 统一采用家族 **8 套浅色预设色盘（默认「暖纸素笺 `#F7F6F2`」）+ 暗色 OLED 纯黑（`#000000`）+ 跨主题锁定语义色**。
5. **零遥测纯净体验**：
   - 移除 Firebase（`google-services`、`firebase-analytics`、`firebase-perf`）与独立泛 AI 聊天主页面入口（保留阅读器内章节总结/正文清洗与 Room 数据库表兼容）。

---

## 二、 已完成进度（阶段 1 – 4 与阶段 5 部分）

### 1. 阶段 1：构建与依赖瘦身
- **`settings.gradle`**：移除 `oxygenx-repository.gradle`、`pinnedOxygenx`、`pinnedUiForks`、`modules/miuix` 子模块强制检查与 `includeBuild('modules/miuix')`，`rootProject.name = 'hydroread'`。
- **`app/build.gradle.kts` & `baselineProfile/build.gradle.kts`**：合并为单一 `mode("app")` flavor；切换 `applicationId = "io.hydroread.app"`；卸载 Firebase、ONNX Runtime、ML Kit 4 语种识别及全部第三方 UI/模糊库。
- **`gradle/libs.versions.toml` & `build.gradle.kts` & `AndroidManifest.xml`**：同步清理已卸载插件/库、`FirebaseInitProvider` 与 `tools:overrideLibrary`；删除 `app/google-services.json`、`app/proguard-manga-engine.pro`。
- **`gradle.properties`**：写入 `ksp.incremental=false`，解决 Windows 下工程在 `D:` 盘、Gradle 缓存在 `C:` 盘导致的 KSP 2 `different roots` 崩溃。
- **漫画全栈 & Firebase & 独立泛 AI 聊天清理**：已删除 `app/src/comic`、`app/src/core`、`app/src/testComic`、`app/src/androidTestComic`、`app/src/main/assets/manga-inpaint`、`feature/manga`、`feature/settings/manga`、`ui/book/manga`、`ui/config/readMangaConfig`、`data/repository/manga`、`domain/model/manga` 及对应测试；清理全部外部引用并在打开/导出入口通过 `Book.isUnsupportedLocalManga` 拦截历史本地漫画目录以防 `EISDIR`。

### 2. 阶段 2：纯原生 HyperOS 4 家族设计底座
目录：`app/src/main/java/io/legado/app/ui/theme/`
- `HyperThemeTokens.kt`：8 套家族预设色盘（`WARM_PAPER` 默认、`PURE_WHITE`、`TERRACOTTA`、`SEA_SALT`、`BAMBOO`、`SAKURA`、`WISTERIA`、`AMBER`）+ OLED 纯黑暗色（`#000000` / `#18181A` / `#222225` / `#14FFFFFF`）+ 锁定语义色。
- `SmoothRoundedCornerShape.kt`：三阶贝塞尔 G2 平滑圆角（`smoothing = 0.6f`）与 `HyperShapes`（`Small 12.dp` / `Medium 16.dp` / `Card 20.dp` / `Sheet 28.dp` / `SheetTop` / `Pill`）。
- `HyperSprings.kt`：7 档物理弹簧谱系（`pagePush`、`tabSwitch`、`sheet`、`sheetExit`、`micro`、`bouncyDetent`、`chart`）、`hyperPressScale` 与 `HyperHighlightIndication`。
- `HyperHaptics.kt`：6 档带 API 版本守卫的 X 轴线性马达触感封装。
- `HyperGlassBlur.kt`：Compose 原生 `GraphicsLayer` 同级兄弟背景录制（`hyperBlurSource`）+ 7 项签名节流闸门 `GlassBlurRecordGate` + API 31+ `RenderEffect.createBlurEffect(..., TileMode.CLAMP)` + 低版本自动降级（`hyperGlassSurface`）。
- `Typography.kt`：13 档中文扫读字号（`letterSpacing = 0.sp`）与 `.tabularNums()`（`tnum` 等宽数字）。
- `ImageSeedColorExtractor.kt`：基于原生 `androidx.palette.graphics.Palette` 的封面主色提取。
- `AppTheme.kt` / `LegadoTheme.kt` / `AdaptivePadding.kt` / `ThemeResolver.kt` / `ThemeComponents.kt`：重写为纯原生单路径，根部 `ColorScheme` 经 `remember` 缓存，`LocalIndication` 包裹在 `MaterialExpressiveTheme` 内部。
- **组件库与业务页纯原生化**：新建纯矢量零斜切 `CapsuleProgressBar.kt`；重写 `AppScaffold.kt` 及 `ui/widget/components/` 组件与业务页面；已删除 12 套旧角色/墨水屏配色、`bg_eink_*` 资源与墨水屏单测。UI 包中已无第三方 UI 库组件调用（仅设置/兼容数据模型中仍保留历史键名）。

### 3. 阶段 3：三栏导航与订阅收拢
- **3 Tab 主框架**：`MainDestination.mainDestinations = persistentListOf(Bookshelf, Explore, My)`，`ordered()` 过滤旧 `home` / `rss` 持久化值；`MainScreen` 移除一级 `Home` / `Rss` Pager 挂载，保留底部 `FloatingBottomBar`（3 Tab 胶囊 Dock）+ 右侧独立 `56.dp` 搜索圆钮（`Icons.Filled.Search`，点击进入全局搜索）。
- **书架续读微岛**：新增 `ui/main/bookshelf/BookshelfContinueReadingIsland.kt`；`BookshelfViewModel` 通过既有 `HomeDashboardUseCase` 聚合最近在读书籍与今日阅读分钟数（未新增 DAO 直连），在 `BookshelfScreen` 顶部渲染续读微岛。
- **RSS 二级路由**：`MainNavKey.MainRouteRss` 与 `MainNavGraph` 的 `entry<MainRouteRss>` 已注册；入口为 `ExploreMainRoute` 顶栏右侧 `ExploreRssCapsuleButton`（经 `MainScreen.onNavigateToRss`）与 `MyScreen` 的「订阅源阅读」项。
- **「我的」降噪与规则聚合**：新增 `ui/main/my/RulesHubScreen.kt` 与 `MainRouteRulesHub`（`MainNavGraph.entry<MainRouteRulesHub>`），收纳替换净化、TXT 目录规则、字典规则、高亮标签 4 项；`MyScreen` 通过 `MyViewModel.OpenRulesHub` 进入。

### 4. 阶段 4：界面几何精修（已落地的代码层）
- 全局 16dp 基准线、顶栏 48dp 内容高度、底部 Dock 下方消融渐变与列表底留白（`>= 96.dp`）。
- 书架：`BookshelfContinueReadingIsland`、空态引导卡、分组筛选与 `PullToRefresh`。
- 「我的」外观折叠卡：`MyScreen.AppearanceCollapsibleCard`（8 枚家族主题色盘 + 跟随系统/浅色/暗色切换入口）。
- 阅读器菜单/朗读浮岛与毛玻璃效果统一走 `HyperShapes` / `hyperGlassSurface`。
- **阶段 5 品牌图标**：`ic_launcher_foreground.xml` / `ic_launcher_foreground_m.xml` 已重绘为「氢阅读」双层毛玻璃书页矢量图标（108dp 视口）；应用名文案已切换为 `氢阅读` / `HydroRead`。
- **阶段 5 文档同步**：`AGENTS.md` 与 `docs/dev/feature-catalog.md` 已更新为新产品名、纯文本单包与 HyperOS 4 纯原生 UI 事实。

---

## 三、 已通过的物理验证（2026-12-20 本轮）

| 检查 | 命令 | 结果 |
|---|---|---|
| Release 打包 | `.\gradlew.bat :app:assembleAppRelease --no-configuration-cache` | **BUILD SUCCESSFUL**（7m 11s，128 tasks；`lintVitalAppRelease` 无错误/警告；`verifyConfigArchitecture` 通过） |
| Debug 打包 | `.\gradlew.bat :app:assembleAppDebug --no-configuration-cache` | **BUILD SUCCESSFUL**（4m 40s，80 tasks；`verifyConfigArchitecture` 通过） |
| Debug 签名校验 | `apksigner verify --verbose ...app-app-universal-debug.apk` | **Verifies**（APK Signature Scheme v2，debug 证书） |

**产物位置**
- Release（未配置签名属性时为 unsigned）：
  - `app/build/outputs/apk/app/release/app-app-universal-release-unsigned.apk`（约 26.4 MB）
  - `app/build/outputs/apk/app/release/app-app-arm64-v8a-release-unsigned.apk`（约 20.0 MB）
  - `app/build/outputs/apk/app/release/app-app-armeabi-v7a-release-unsigned.apk`（约 19.5 MB）
- Debug（可安装，applicationId `io.hydroread.app.debug`，versionName `3.26.34_debug`）：
  - `app/build/outputs/apk/app/debug/app-app-arm64-v8a-debug.apk`（约 67.5 MB，推荐真机测试）
  - `app/build/outputs/apk/app/debug/app-app-armeabi-v7a-debug.apk`（约 67.1 MB）
  - `app/build/outputs/apk/app/debug/app-app-universal-debug.apk`（约 73.9 MB）

**尚未复跑的验证（见第四节）**：`testAppDebugUnitTest` 全量单测、`lintAppDebug` 全量 lint、`git diff --check` 以外的真机/模拟器实屏验收。

---

## 四、 待办路线图（阶段 5 剩余）

1. **全量单测复跑**（`app/src/test` 现有 523 个测试文件；已删除漫画/旧主题相关测试）：
   ```powershell
   $env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
   .\gradlew.bat verifyConfigArchitecture testAppDebugUnitTest lintAppDebug --no-configuration-cache --console=plain
   ```
   若有失败，优先检查受 3-Tab 导航、主题引擎精简和旧 View 组件删除影响的用例。
2. **模拟器实屏验收**（SOP）：
   - 启动 `$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe -avd Pixel_10a -no-snapshot-load -no-audio -no-boot-anim`，安装 `installAppDebug` 并启动 `io.hydroread.app.debug/io.legado.app.ui.main.MainActivity`。
   - 分别验收 **浅色暖纸模式** 与 **暗色 OLED 纯黑模式**（`adb shell cmd uimode night yes`）下的书架（含续读微岛/空态）、发现（顶栏订阅胶囊）、我的（含外观展开态）、搜书页与阅读器浮岛；逐图核查 0px 顶栏对齐、无裁切、色温/纯黑统一、无冗余按钮/断层、Dock 无遮挡。完毕后 `adb emu kill`。
3. **质量自检报告**：按 `C:\Users\83836\.gemini\config\global_workflows\qcreview.md` 输出《代码变更后质量自检报告》，并补齐 `git diff --check` 结论。
4. **可选：正式签名 Release**：配置 `RELEASE_STORE_FILE` / `RELEASE_STORE_PASSWORD` / `RELEASE_KEY_ALIAS` / `RELEASE_KEY_PASSWORD`（gradle property）后执行 `assembleAppRelease` 生成可分发签名包。

---

## 五、 关键环境与防坑备忘

- **SDK 环境变量**：PowerShell 子会话中调用 `.\gradlew.bat` 建议前置 `$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"`（本机 SDK `/c/Users/83836/AppData/Local/Android/Sdk`，build-tools `37.0.0`）。
- **签名**：本机当前未配置 `RELEASE_STORE_FILE` 等属性，故 `release` / `noR8` 产物为 unsigned；`debug` 使用默认调试签名（可用 `apksigner verify` 校验）。
- **PowerShell 5.1 语法**：严禁 `&&` / `||` / `rm -rf` / `grep` / `**/*.kt`；递归搜源码用 `Get-ChildItem -Path app/src -Recurse -Filter "*.kt"`。
- **Git 行尾提示**：仓库工作区存在 LF→CRLF 转换警告（`git diff --check` 退出码仍为 0），提交前关注 `git status` 不要带入 `build/`、`.workbuddy/` 等忽略目录。
- **架构护栏**：根目录 `build.gradle.kts` 的 `verifyConfigArchitecture` 会随构建运行；严禁在 UI/ViewModel 新增 DAO 直连、`AppConfig` 导入或 `getPref*/putPref*`；删除或减少基线直连时需同步下调 `build.gradle.kts` 中对应基线。
- **Room Schema 兼容**：`AppDatabase.kt` 中的实体声明列表保持不变，避免破坏已有数据库迁移校验。
- **残留说明**：UI 层已无第三方 UI 框架组件调用；设置/领域模型中仍保留少量历史键名（如 `EInk` 兼容字段），后续清理时需按迁移约束评估数据库兼容，不可直接删除枚举/字段。

---

## 六、 一键续接指令

直接发送以下指令即可继续阶段 5 剩余工作：

> 请读取 docs/dev/hydroread-hyperos4-handoff.md，从阶段 5 待办开始：先跑 `testAppDebugUnitTest` / `lintAppDebug` 并修复失败，再用 Pixel_10a 完成浅色与 OLED 暗色实屏验收，最后输出质量自检报告。
