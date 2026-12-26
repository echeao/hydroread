# 「氢阅读 (HydroRead)」项目交接文档

> **交接节点**：2026-12-26（基于 `main` 最新代码 `7819849` 及本轮 CI 打包工作流提交）。
> **当前状态**：P0（Issue #35）、P1（Issue #34）、两轮设置项精简与界面细节精修已全部落地 `main`；手动触发的 GitHub Actions 打包与 Free 容量自动清理工作流已就绪。**Issue #33（P2）仍处于暂停状态，等待用户确认真机验包反馈后再推进。**

---

## 一、 产品定案总纲

1. **品牌与包名**：
   - 应用名：**氢阅读**（繁：`氫閱讀`，英：`HydroRead`）。
   - Android `applicationId`：**`io.hydroread.app`**（Debug 为 `io.hydroread.app.debug`）；源码 Kotlin `namespace` 保持 **`io.legado.app`**（兼容 Room 数据库与书源）。
2. **纯文字阅读器单包定位**：
   - 单一发行变体 `mode("app")`（`appDebug` / `appRelease` / `appNoR8`），彻底移除漫画栈、本地/云端漫画 AI 翻译、Firebase 与独立泛 AI 聊天入口。
   - 保留完整文本书源生态（`:modules:rhino`、`jsoup 1.16.2`、`hutool-crypto 5.8.22`）、阅读器渲染岛、TTS/HttpTTS 朗读、WebDAV 同步与 Ktor `WebService`。
3. **导航与视觉体系**：
   - 零第三方 UI 框架（禁用 `miuix` / `mochi` / `coui` / `oxygenx` / `haze` / `kyant` / `materialkolor`），纯原生 Jetpack Compose 实现 HyperOS 4 家族设计系统（8 套浅色主题色盘 + OLED 纯黑暗色，无全局电纸书模式，仅保留阅读器内纸张背景）。
   - 3-Tab 悬浮玻璃 Dock（`书架` / `发现` / `我的`）+ 右侧独立 `56dp` 全局搜索圆钮；书架顶部融合续读微岛与今日阅读时长；RSS 订阅降级为二级路由 `MainRouteRss`；低频规则聚合于 `MainRouteRulesHub`。

---

## 二、 已完成进度（截至 2026-12-26）

- **P0 / P1 收敛与清理（已关闭）**：
  - **Issue #35（P0）**：全部完成并关闭。
  - **Issue #34（P1）**：全部完成并关闭（`home -> homepage`、`explore`、`rss/source`、`settings` 模块收口至 `94f0faa`）。
- **顶栏滚动锁死修复 & 两轮设置项精简（直推 `main`）**：
  - `77d5f8c`：修复「我的」等一级页面无法滑动（`GlassMediumFlexibleTopAppBar`）与 `HyperGlassBlur` 120Hz 绘制自激循环，精简主设置项（`ThemeConfigScreen` / `CoverConfigScreen` / `OtherConfigScreen`）。
  - `1478772`：精简阅读设置与阅读内面板（`SystemMenuPage` / `MoreConfigSheet` / `ReadSetting` / `ReadConfigScreen` / `BookshelfConfigSheet`）。
  - `cf437fe`：精简正文排版（16 → 9）、标题排版（13 → 6）、页眉/页脚（9/10 → 5/5）与边距（3 Tab/12 滑块 → 单页 4 边）。
  - `57ae8ce`：精简下载缓存（12 → 7，线程上限 `1..32`）、备份恢复（16 → 11）、隐私设置（关闭主开关时折叠为 3 项，搜索自动引导至主开关）与重复项去重（`OtherConfigScreen` 15 → 14）。
  - `8d1185f`：精简朗读设置（`MultiRoleRuleRouteScreen` 7 → 2，`ReadAloudConfigContent` 改为单页 2 组 10 项核心 TTS 控件，BGM 音量滑块仅在开启背景音乐分配时显示）。
- **界面与细节精修（`d3ea057..7819849`）**：
  - `d3ea057`：全局 `SectionTitle` 左对齐并统一 `BookshelfContinueReadingIsland` 封面样式。
  - `4352fe6`：加宽 `StyleCard` 避免文字换行并为纯图标操作按钮补充标签。
  - `694cc8e`：区分 `ReaderMoreActionsSheet` 中编码与分段图标。
  - `2d0ff1c`：修复默认封面竖排标题与书脊重叠、孤立标点换行并将默认圆角升级至 `8dp`。
  - `bc772d8`：弹出模态 Sheet 时隐藏菜单遮罩并将信息/边距面板贴底停靠。
  - `7819849`：书架封面与角标圆角由 `4dp` 升级至 `8dp`。
- **GitHub Actions 手动打包与 Free 容量自动治理**：
  - `.github/workflows/build-apk.yml`：新增 `workflow_dispatch` 手动打包 workflow（支持 `appRelease` / `appDebug` / `appNoR8`、`arm64-v8a` / `universal` / `all`、`version_code_override` 与 `cleanup_storage` 开关）；只读复用 `verify.yml` 的 Gradle 缓存（`cache-read-only: true`），产物 `retention-days: 7` 且 `compression-level: 0`。
  - `.github/workflows/verify.yml`：补充 `cache-cleanup: on-success`、报告产物 `retention-days: 7`，并在 `main` push 后自动运行 `prune-storage` job 清理旧缓存与产物。
  - `scripts/prune-gh-actions-storage.sh`：支持 `--dry-run`，按缓存前缀保留最新 1 份，APK 产物保留最新 2 份，Verify 报告保留最新 3 份，并输出清理前后容量汇总到 Job Summary。

---

## 三、 最新安装包与签名说明

### 最新已交付 APK（基于 `7819849`）
- **文件名**：`hydroread-3.26.34-arm64-v8a-7819849.apk`（私有 Google Drive ID：`1UY2q5jfJoKPQCB0s9-0iD4Wd7C0wKetb`）
- **包名与版本**：`io.hydroread.app` / `3.26.34`（`versionCode: 32641`，`minSdk: 26`，`targetSdk: 37`，`arm64-v8a`）
- **体积与 DEX**：**18.83 MiB**（`19,745,633` 字节），`4` 个 `classes*.dex`（压缩后 `10.68 MiB` / 解压后 `22.58 MiB`）
- **签名校验**：`apksigner verify` 通过（`V2 = true`，`V3 = true`，`V1 = false`，`1` 个签名者）
- **APK SHA-256**：`207b77202090534e8fa94b2ef737dcad40b0ecb23e4f3042020af8a9dd7e461c`

### 固定验包签名与覆盖安装
- **固定密钥文件**：`hydroread-dev-release.keystore`（**不在 Git 仓库内**；本地开发机位于 `~/.android/hydroread-dev-release.keystore`，私有 Google Drive 备份 ID：`1yM9_91cNqzp2bS6rUpOSla89XuNkSeni`）
- **证书别名**：`hydroread_dev`（PKCS12 / RSA 2048，有效期至 `2054-05-11`）
- **证书 SHA-256 指纹**：`A3:88:B6:79:C9:2A:65:E9:12:3F:E8:20:90:26:E4:E1:D9:69:C4:E2:A9:87:72:1A:E3:7E:6C:C5:E5:41:8F:9D`
- **GitHub Actions 覆盖安装配置**：如需 `Build APK` workflow 直接产出可覆盖安装 `7819849` 的正式签名包，请在 GitHub 仓库 `Settings -> Secrets and variables -> Actions` 配置以下 4 个 Secrets（切勿将密钥或密码提交进仓库）：
  - `KEYSTORE_BASE64`（`base64 -w 0 hydroread-dev-release.keystore` 的输出）
  - `KEYSTORE_PASSWORD`
  - `KEY_ALIAS`（固定验包密钥为 `hydroread_dev`）
  - `KEY_PASSWORD`
- 未配置 Secrets 时，workflow 会自动回退为临时自签名密钥并在 Job Summary 中标注警告。

---

## 四、 当前待办与已知状态

1. **真机验包反馈（最高优先级）**：等待用户对 `hydroread-3.26.34-arm64-v8a-7819849.apk` 的真机测试反馈（滑动顺畅度、精简设置项交互、排版/边距/朗读弹层、封面圆角与排布、覆盖安装体验等）。
2. **Issue #33（P2 重构，已暂停）**：拆解超大类（`BookshelfScreen` / `ReadBookController` / `HomeScreen` / `ReadAloudService`）、迁移剩余 45 个 XML 布局并移除 `EmptyMessageView.kt`、缩减 `lint-baseline.xml`。**未经用户确认验包通过，不得主动启动。**
3. **已知 `Verify` CI 历史失败项（可选独立清理）**：此前 `1478772` 在 GitHub Actions `Verify` 中存在 `HomeScreen.kt:347` `LocalContextGetResourceValueCall` lint 报错及 4 个单测失败（含 `TopBarMenuIdContractTest.kt:96`）。

---

## 五、 协作流程、红线与打包指引

- **分支与提交策略**：仅保留 `main` 分支；本地验证后按职责**分批原子提交直推 `main`**，不走冗余 PR、严禁 `force-push`。
- **严禁触碰**：
  - 保留 `app/cronetlib/`（5 个 JAR）、`app/cronet-proguard-rules.pro`、`app/download.gradle`、`modules/web/`
  - 不要升级 `jsoup`（≤ `1.16.2`）或 `hutool`（固定 `5.8.22`）
  - 保留 `ksp(libs.room.compiler)`
  - 禁止弱化 `verifyConfigArchitecture` 或 `app/lint-baseline.xml`
  - 在 P2 XML 迁移完成前保留 `EmptyMessageView.kt`
  - 不要修改仓库根目录 `settings.gradle`（CI 运行期会自动移除 `maven.aliyun.com` 并注入 Google Maven Central 镜像）
- **推荐打包方式（省时省对话额度）**：
  - 在 GitHub 仓库 `Actions -> Build APK -> Run workflow` 手动触发（默认 `appRelease` + `arm64-v8a`，`versionCode` 在 `32641` 基础上按 `run_number` 自动递增）。
  - **GitHub Free 容量保护**：`build-apk.yml` 只读复用 `verify.yml` 缓存、不写重复缓存；两套 workflow 产物保留期均为 `7` 天且末尾调用 `scripts/prune-gh-actions-storage.sh` 自动清理旧缓存与多余产物。
- **本地回退打包避坑**：
  - 若需在远程 VM 本地打包，复用持久化构建副本 `~/.cache/hydroread-build`（不要删），并在构建副本的 `settings.gradle` 中移除 `maven.aliyun.com`、改用 `https://maven-central.storage-download.googleapis.com/maven2/`；`appRelease` 分两阶段跑（先 `:app:compileAppReleaseKotlin`，停 daemon 后再跑 `:app:packageAppRelease -x lintVital*`）。
  - 注意当前浅克隆 `git rev-list --count HEAD` 仅数十条，不要直接用作 `COMMIT_NUMBER`（否则 `versionCode` 会降级）；应基于 `32641` 递增。

---

## 六、 新对话一键交接提示词

直接复制下方内容开启新对话：

> 请先阅读仓库的 `AGENTS.md` 和 `docs/dev/hydroread-hyperos4-handoff.md` 建立上下文。当前 `main` 已包含 P0/P1 收敛、两轮设置精简、界面精修（至 `7819849`）以及手动触发的 GitHub Actions 打包与 Free 容量清理工作流。先不要主动启动已暂停的 Issue #33（P2）；打包默认引导我用 GitHub Actions `Build APK`（若需覆盖安装先确认 4 个签名 Secrets 是否已配置）。接下来按我的指令继续。
