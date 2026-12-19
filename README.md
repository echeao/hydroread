# 氢阅读 (HydroRead)

<p align="left">
  <a href="https://github.com/echeao/hydroread">简体中文</a> ｜
  <a href="https://github.com/echeao/hydroread/blob/main/English.md">English</a>
</p>

## 📖 介绍

**氢阅读（HydroRead）** 是一款专注于纯文本阅读的开源 Android 阅读器，基于开源项目
[阅读 (Legado)](https://github.com/gedoor/legado) 演进而来。项目采用纯原生 Jetpack Compose 实现
HyperOS 4 家族化设计，剔除漫画、有声书与第三方 UI 框架，保留完整的文本书源生态与本地阅读能力。

- 包名：`io.hydroread.app`（Debug 变体为 `io.hydroread.app.debug`）
- 最低支持：Android 8.0（API 26）

---

## ✨ 特性

- **纯文本定位**：仅保留 TXT / EPUB 本地阅读与文本书源，不包含漫画与音频模块。
- **HyperOS 4 家族设计**：8 套浅色主题色盘（默认暖纸素笺）+ OLED 纯黑暗色模式；G2 平滑圆角、物理弹簧动效、X 轴线性马达触感与原生毛玻璃效果。
- **零第三方 UI 框架**：界面全部由 Jetpack Compose 原生实现，不依赖 miuix、mochi、coui、oxygenx 等外部组件库。
- **3-Tab 悬浮导航**：底部「书架 / 发现 / 我的」毛玻璃胶囊 Dock + 独立全局搜索圆钮；书架顶部融合「继续阅读」微岛与今日阅读时长。
- **完整书源生态**：支持 Rhino JS、XPath、CSS、正则等多种书源与 RSS 规则；RSS 订阅收纳为二级入口。
- **高度自定义阅读**：字体、背景、行距、段距、简繁转换、翻页模式（覆盖 / 仿真 / 滑动 / 滚动）等。
- **朗读与同步**：本地 TTS / HttpTTS 朗读、WebDAV 云备份与局域网 Ktor Web 服务。
- **零遥测**：已移除 Firebase 等统计与崩溃分析组件，不收集用户数据。

---

## 🛠️ 从源码构建

环境要求：

- JDK 21
- Android SDK Platform 37 / Build-Tools 37（`compileSdk = 37`，`compileSdkMinor = 2`）
- Node.js 22 + pnpm 9（仅构建 `modules/web` 前端时需要）

在 `local.properties` 中配置 `sdk.dir`，或设置环境变量 `ANDROID_HOME`。项目不再依赖 Git 子模块，
直接克隆即可构建：

```shell
# 编译 Debug 变体（可直接安装测试，使用默认调试签名）
.\gradlew.bat :app:assembleAppDebug

# 打包 Release 变体（开启 R8 与资源压缩，需要签名属性才会生成已签名 APK）
.\gradlew.bat :app:assembleAppRelease

# 不开启 R8 的 Release 排障包
.\gradlew.bat :app:assembleAppNoR8

# 单元测试、Lint、架构检查
.\gradlew.bat testAppDebugUnitTest lintAppDebug verifyConfigArchitecture --no-configuration-cache

# 构建 Web 前端资源
pnpm --dir modules/web build
```

Release 签名通过在 `gradle.properties` 中提供以下属性启用：`RELEASE_STORE_FILE`、
`RELEASE_STORE_PASSWORD`、`RELEASE_KEY_ALIAS`、`RELEASE_KEY_PASSWORD`。未配置时 Release 产物为
unsigned APK。

`appDebug` 产物位于 `app/build/outputs/apk/app/debug/`，`appRelease` 产物位于
`app/build/outputs/apk/app/release/`。

---

## 💬 反馈

- 问题与建议：[GitHub Issues](https://github.com/echeao/hydroread/issues)
- 版本发布：[GitHub Releases](https://github.com/echeao/hydroread/releases)

---

## ❤️ 致谢

感谢以下开源项目提供的技术基础与灵感：

- [gedoor/legado](https://github.com/gedoor/legado)：本项目的上游基础
- [Luoyacheng/legado](https://github.com/Luoyacheng/legado)、[rimvoid/legado](https://github.com/rimvoid/legado)：扩展功能参考
- [komikku-app/komikku](https://github.com/komikku-app/komikku)：界面与组件实现参考
- [FoedusProgramme/Gramophone](https://github.com/FoedusProgramme/Gramophone)：界面与取色实现参考
- [Calvin-LL/Reorderable](https://github.com/Calvin-LL/Reorderable)：拖动排序实现参考
- 以及所有被使用到的开源库与社区贡献者

---

## 📄 许可证

本项目遵循 [GNU General Public License v3.0](LICENSE) 发布。部分代码继承自上游
[Legado](https://github.com/gedoor/legado)，其版权与许可声明同样适用。

---

## ⚠️ 用户协议与免责声明

> **【特别提示】**
> 在下载、安装或使用本软件前，请您务必仔细阅读并充分理解本协议及免责声明的全部内容。您一旦下载、安装或使用本软件，即视为已阅读、理解并同意接受本声明的全部内容。

### 一、软件性质说明

1. 本软件是一款用户可配置的本地化网页内容浏览工具，提供网页访问、内容解析、文本提取、阅读排版与数据管理等技术功能。
2. 本软件默认状态下不预置、不内置、不提供任何第三方网站内容、数据资源或解析规则。
3. 本软件开发者不提供任何内容运营、内容存储、内容发布或内容传播服务。
4. 用户可基于自身需求，自行配置或导入第三方规则，以实现对公开网页内容的个性化浏览与处理。

### 二、用户行为与规则说明

1. 用户可自行创建、编辑、导入或使用第三方分享的解析规则（以下简称“规则”）。
2. 相关规则仅用于定义网页内容的获取、提取与显示方式，其来源、合法性、准确性与适用性均由用户自行判断并承担责任。
3. 用户使用规则访问第三方网站时，相关网络请求由用户设备直接向目标网站发起并接收数据。本软件仅提供本地解析与展示能力，不对第三方网站内容进行修改、编辑或再分发。
4. 用户应遵守所在地法律法规、网络安全要求以及相关网站的服务协议与版权规范，不得利用本软件从事侵犯知识产权、非法传播、未授权数据获取、破坏网络服务或其他违法违规行为。

### 三、第三方内容与社区说明

1. 任何由第三方建立或维护的规则分享平台、论坛、交流群组、网站或其他社区，均属于独立运营的第三方平台，与本软件开发者无隶属关系。
2. 开发者不参与第三方规则、内容或社区的制作、发布、运营、维护与传播行为，亦不对相关内容承担主动审查义务。
3. 用户因使用第三方规则或访问第三方网站而产生的风险，包括但不限于版权纠纷、数据安全风险、网络访问风险或其他法律风险，应由相关行为主体依法承担相应责任。

### 四、隐私与数据说明

1. 本软件主要功能运行于用户本地设备，不设立用于提供网页内容服务的自有内容服务器。
2. 本软件不会主动收集、上传或存储用户的阅读内容、规则列表、浏览记录或其他个人隐私数据。
3. 本软件不集成第三方统计、广告或崩溃分析 SDK。
4. 部分网络、存储或同步权限，仅用于实现用户主动启用的本地备份、WebDAV 同步或跨设备数据同步等功能。

### 五、知识产权保护

1. 开发者尊重并保护知识产权权利人的合法权益，并反对任何侵犯著作权、商标权或其他合法权益的行为。
2. 用户应确保其使用本软件获取、处理或访问相关内容的行为符合适用法律法规及权利要求。
3. 若权利人认为某些第三方规则存在涉嫌侵权情形，可依法向相关内容实际托管方主张权利。
4. 权利人亦可向开发者提交包含身份证明、权属证明、具体规则信息及相关说明的有效通知。开发者将在合理技术能力范围内，对涉嫌违规规则采取必要处理措施。
