# HydroRead (氢阅读)

<p align="left">
  <a href="https://github.com/echeao/hydroread">简体中文</a> ｜
  <a href="https://github.com/echeao/hydroread/blob/main/English.md">English</a>
</p>

## 📖 Introduction

**HydroRead** is an open-source Android reader focused on plain-text reading, evolved from the
open-source project [Legado (阅读)](https://github.com/gedoor/legado). It is built entirely with
native Jetpack Compose using a HyperOS 4 family design language, without comic/audio modules or
third-party UI frameworks, while keeping the full text book-source ecosystem.

- Application ID: `io.hydroread.app` (Debug variant: `io.hydroread.app.debug`)
- Minimum Android version: Android 8.0 (API 26)

---

## ✨ Features

- **Plain-text focus**: TXT / EPUB local reading and text book sources only; no comic or audio modules.
- **HyperOS 4 family design**: 8 light palettes (Warm Paper default) plus OLED pure-black dark mode; G2 smooth rounded corners, physics springs, haptic feedback and native glass blur effects.
- **Zero third-party UI frameworks**: The entire UI is implemented natively with Jetpack Compose, with no dependency on miuix, mochi, coui, oxygenx or similar libraries.
- **3-tab floating navigation**: A glass capsule dock with Bookshelf / Explore / My plus a standalone global search button. The bookshelf header integrates a continue-reading island and today's reading time.
- **Full book-source ecosystem**: Rhino JS, XPath, CSS and regex book-source and RSS rules. RSS subscriptions are accessible as a secondary route.
- **Customizable reading**: Fonts, backgrounds, line/paragraph spacing, Chinese script conversion, and multiple page-turn modes (cover / simulation / slide / scroll).
- **Read aloud and sync**: Local TTS / HttpTTS, WebDAV cloud backup and a LAN Ktor web service.
- **No telemetry**: Firebase and other analytics/crash-reporting components have been removed.

---

## 🛠️ Building from Source

Requirements:

- JDK 21
- Android SDK Platform 37 / Build-Tools 37 (`compileSdk = 37`, `compileSdkMinor = 2`)
- Node.js 22 + pnpm 9 (only for building the `modules/web` frontend)

Set `sdk.dir` in `local.properties` or export `ANDROID_HOME`. The project no longer uses Git
submodules, so a plain clone is sufficient:

```shell
# Debug build (installable with the default debug key)
.\gradlew.bat :app:assembleAppDebug

# Release build (R8 + resource shrinking; produces a signed APK only when signing properties are set)
.\gradlew.bat :app:assembleAppRelease

# Release build without R8 for troubleshooting
.\gradlew.bat :app:assembleAppNoR8

# Unit tests, lint and architecture checks
.\gradlew.bat testAppDebugUnitTest lintAppDebug verifyConfigArchitecture --no-configuration-cache

# Build the web frontend
pnpm --dir modules/web build
```

Release signing is enabled by providing `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`,
`RELEASE_KEY_ALIAS` and `RELEASE_KEY_PASSWORD` in `gradle.properties`. Without them, release
artifacts are unsigned APKs.

Debug APKs are written to `app/build/outputs/apk/app/debug/`, release APKs to
`app/build/outputs/apk/app/release/`.

---

## 💬 Feedback

- Issues and suggestions: [GitHub Issues](https://github.com/echeao/hydroread/issues)
- Releases: [GitHub Releases](https://github.com/echeao/hydroread/releases)

---

## ❤️ Acknowledgements

Thanks to the following open-source projects for their foundations and inspiration:

- [gedoor/legado](https://github.com/gedoor/legado): the upstream foundation of this project
- [Luoyacheng/legado](https://github.com/Luoyacheng/legado) and [rimvoid/legado](https://github.com/rimvoid/legado): feature references
- [komikku-app/komikku](https://github.com/komikku-app/komikku): UI and component references
- [FoedusProgramme/Gramophone](https://github.com/FoedusProgramme/Gramophone): UI and color extraction references
- [Calvin-LL/Reorderable](https://github.com/Calvin-LL/Reorderable): drag-and-drop reordering reference
- And all other open-source libraries and community contributors involved

---

## 📄 License

This project is licensed under the [GNU General Public License v3.0](LICENSE). Portions of the code
derive from upstream [Legado](https://github.com/gedoor/legado), whose copyright and license notices
continue to apply.

---

## ⚠️ Disclaimer

> Please read this disclaimer carefully before downloading, installing or using this software. By
> downloading, installing or using it, you acknowledge that you have read and agree to the terms
> below.

1. This software is a user-configurable local web content reading tool providing web access,
   content parsing, text extraction, reading layout and data management. It does not bundle any
   third-party website content, data resources or parsing rules.
2. Users may create, edit, import or use third-party rules at their own discretion. Rules only
   define how web content is fetched, extracted and displayed; their source, legality, accuracy and
   applicability are the user's responsibility.
3. Network requests to third-party websites are initiated directly by the user's device. The
   software only provides local parsing and display capabilities and does not modify, edit or
   redistribute third-party website content.
4. Users must comply with applicable laws, cybersecurity requirements and website terms of service,
   and must not use this software for infringement, illegal distribution, unauthorized data
   acquisition, disruption of network services or other unlawful activities.
5. This software runs locally, does not operate its own content servers, does not collect, upload or
   store reading content, rule lists, browsing history or other personal data, and does not
   integrate third-party analytics, advertising or crash-reporting SDKs.
6. The software is provided "as is", without warranty of any kind. The developers are not liable for
   risks arising from the use of third-party rules or access to third-party websites.
