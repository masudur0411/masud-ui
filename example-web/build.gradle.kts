// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

/**
 * 网页示例。页面取自 `:example` 的 commonMain，图片等 Skia 实现取自 `:example-desktop`，
 * 这里只写依赖浏览器接口的部分。
 */
val repository = rootProject.layout.projectDirectory
val nativeImports =
    "; import ui.masud.nativecompat.*; import kotlin.jvm.*; import kotlin.concurrent.Volatile"

val syncExampleSources by tasks.registering(Sync::class) {
    from(repository.dir("example/src/commonMain/kotlin"))
    from(repository.dir("example-desktop/src/main/kotlin")) {
        include(
            "ui/masud/demo/common/DemoEffects.desktop.kt",
            "ui/masud/demo/DemoLocale.desktop.kt",
            "ui/masud/demo/DemoPhotos.kt",
            "ui/masud/demo/DemoViewport.desktop.kt",
            "ui/masud/demo/about/TiltEffect.desktop.kt",
            "ui/masud/demo/catalog/CatalogInput.desktop.kt",
            "ui/masud/demo/pages/vibrancy/PhotoDecoder.desktop.kt",
        )
    }
    into(layout.buildDirectory.dir("shared/kotlin"))
    filteringCharset = "UTF-8"
    val imports = nativeImports
    inputs.property("nativeImports", imports)
    filter { line: String ->
        when {
            line.startsWith("package ") -> line + imports

            // Kotlin/Wasm 的 String 不实现 java.io.Serializable，泛型上界放宽
            "fun <T" in line -> line.replace("T : Serializable", "T : Any").replace("S : Serializable", "S : Any")

            // 裁切换成网页上更快的实现，见 RoundedClip.kt
            line == "import androidx.compose.ui.draw.clip" -> "import ui.masud.platform.clip"

            // 列表提前搭好下一屏，见 LazyCache.kt
            line == "import androidx.compose.foundation.lazy.rememberLazyListState" ->
                "import ui.masud.platform.rememberLazyListState"

            line == "import androidx.compose.foundation.lazy.grid.rememberLazyGridState" ->
                "import ui.masud.platform.rememberLazyGridState"

            // 由兼容代码提供
            line == "import kotlinx.coroutines.IO" -> ""

            else -> line
        }
    }
}

val demoVersion = "0.1." + (System.getenv("GOO_VERSION_CODE") ?: property("EXAMPLE_VERSION_CODE"))
val generateVersion by tasks.registering {
    val version = demoVersion
    val target = layout.buildDirectory.file("shared/version/DemoVersion.kt")
    inputs.property("version", version)
    outputs.file(target)
    doLast {
        target.get().asFile.apply { parentFile.mkdirs() }
            .writeText("package ui.masud.demo\n\ninternal const val DemoVersionName = \"$version\"\n")
    }
}

// 图标、图片与字体，和网页放在一起按需下载
val syncWebResources by tasks.registering(Sync::class) {
    from(repository.dir("example/src/commonMain/composeResources"))
    from(repository.dir("masud-icons/src/androidMain/assets"))
    // Nothing 系统里的字体没有再分发授权，不随网页公开。点阵字体换成 resources 里的 Doto
    from(repository.dir("masud-nothing/src/androidMain/assets")) { include("licenses/**") }
    from(repository.dir("example-native/resources"))
    from(layout.projectDirectory.dir("resources"))
    into(layout.buildDirectory.dir("app/masud-resources"))
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig { outputFileName = "masud-demo.js" }
        }
        binaries.executable()
        compilations.named("main") {
            compileTaskProvider.configure { dependsOn(syncExampleSources, generateVersion) }
        }
    }
    sourceSets {
        all {
            languageSettings.optIn("androidx.compose.ui.ExperimentalComposeUiApi")
            languageSettings.optIn("androidx.compose.ui.InternalComposeUiApi")
            languageSettings.optIn("androidx.compose.foundation.ExperimentalFoundationApi")
            languageSettings.optIn("kotlin.js.ExperimentalWasmJsInterop")
        }
        val wasmJsMain by getting {
            kotlin.srcDir(layout.buildDirectory.dir("shared/kotlin"))
            kotlin.srcDir(layout.buildDirectory.dir("shared/version"))
            resources.srcDir(layout.buildDirectory.dir("app"))
            dependencies {
                implementation(project(":web:masud-compose"))
                implementation("org.jetbrains.kotlinx:kotlinx-browser:0.5.0")
                implementation("org.jetbrains.androidx.navigationevent:navigationevent-compose:1.1.0")
                implementation("org.jetbrains.compose.ui:ui-backhandler:${libs.versions.composeMultiplatform.get()}")
            }
        }
    }
}

// 用自己编译的 Skia 运行库替换官方的，文字移动和缩放时才不抖，由 web/scripts/build_skiko_web.py 生成。没有生成时沿用官方的
val steadyTextRuntime = repository.dir("web/build/skiko")
tasks.matching { it.name == "unpackSkikoWasmRuntime" }.configureEach {
    val runtime = steadyTextRuntime.asFile
    inputs.files(fileTree(runtime))
    doLast {
        val official = outputs.files.asFileTree.files
        runtime.listFiles().orEmpty().forEach { own ->
            official.single { it.name == own.name }.let { own.copyTo(it, overwrite = true) }
            logger.lifecycle("Using ${own.name} with steady text")
        }
    }
}

tasks.named("wasmJsProcessResources") { dependsOn(syncWebResources) }
