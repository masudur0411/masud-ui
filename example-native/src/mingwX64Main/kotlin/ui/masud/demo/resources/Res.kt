// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.resources

import ui.masud.nativewin.nativeResourceBytes

/** 与 Compose 资源插件生成的入口同形，从程序旁的 `resources` 目录读取同一批文件。 */
internal object Res {
    suspend fun readBytes(path: String): ByteArray = nativeResourceBytes(path)
}
