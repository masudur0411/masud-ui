// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import ui.masud.ios.MasudIosTheme
import ui.masud.theme.MasudGraphics

class ReferenceActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        DemoLanguage.initialize(this, languageOverride = intent.getStringExtra("language"))
        val start = intent.getStringExtra("start") ?: "home"
        MasudGraphics.forceGlsl = intent.getBooleanExtra("glsl", false)
        MasudGraphics.glslEnabled = intent.getBooleanExtra("enableGl", true)
        MasudGraphics.legacyFullLiquidGlass = intent.getBooleanExtra("fullGlass", false)
        Log.i(
            "MasudReference",
            "scene=$start shaders=${MasudGraphics.shaders} blur=${MasudGraphics.blur} force=${MasudGraphics.forceGlsl} full=${MasudGraphics.legacyFullLiquidGlass}",
        )
        setContent {
            if (start == "tracking") {
                MasudIosTheme(isDark = isSystemInDarkTheme(), glass = true, blur = true) { GlassTracking() }
            } else {
                EffectsDemo(start)
            }
        }
    }
}
