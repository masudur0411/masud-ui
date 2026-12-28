<div align="center">

<img src="docs/logo.jpg" width="112" height="112" alt="Masud UI">

# Masud UI

**Complete Liquid Glass, elastic spring physics, icons, Material 3, Markdown, Nothing theme, navigation & multiplatform Compose UI suite.**

[![License](https://img.shields.io/badge/license-MIT-blue?style=flat-square)](LICENSE)
![Platform: Android & Multiplatform](https://img.shields.io/badge/platform-Android%20%7C%20Desktop%20%7C%20iOS%20%7C%20Web-3DDC84?style=flat-square)
![Package: ui.masud](https://img.shields.io/badge/package-ui.masud-black?style=flat-square)

</div>

## Modules Included

| Module | Description |
|---|---|
| `masud-ui` | Core Android Liquid Glass, backdrop blur, elastic physics, switches, sliders, search bars, progress rings, popovers, sheets, dialogs, themes & edge-to-edge helpers |
| `masud-icons` | Vector icon packs & Lucide/Ionicons assets |
| `masud-m3` | Material 3 components & adaptive wrappers |
| `masud-material3` | Extended Material 3 theme & motion helpers |
| `masud-markdown` | Compose Markdown renderer |
| `masud-nothing` | Minimal dot-matrix / Nothing-inspired theme & typography |
| `masud-navigation3` | Navigation 3 animated transitions & containers |
| `masud-nav-typed` | Type-safe navigation helpers |
| `masud-ios` | iOS UIKit / SwiftUI interop helpers |
| `masud-lint` | Android Lint checks for `ui.masud.*` APIs |
| `masud-showcase` | Component showcase library |
| `example`, `example-desktop`, `example-native`, `example-web` | Demo apps across Android, Desktop, Native & Web |

## Quick Start (Android Core Module)

Copy `masud-ui/` into your Android project root:

```kotlin
// settings.gradle.kts
include(":masud-ui", ":app")
```

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(project(":masud-ui"))
}
```

Or build the release `.aar` directly:

```bash
./gradlew :masud-ui:assembleRelease
```

Output: `masud-ui/build/outputs/aar/`

## License

Released under the **MIT License** — see [LICENSE](LICENSE) for details.
