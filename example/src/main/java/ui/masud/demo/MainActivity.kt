// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import ui.masud.icons.MasudLucide
import ui.masud.utils.masudEnableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(DemoLanguage.localizedContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        masudEnableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val appContext = applicationContext
        PreloadScope.launch { MasudLucide.preload(appContext) }
        setContent {
            DemoRoot(
                startRoute = intent?.getStringExtra("start_route"),
                blurSection = intent?.getIntExtra("blur_section", -1) ?: -1,
            )
        }
    }
}

private val PreloadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
