// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.resources

import ui.masud.platform.loadWebResource

/** 与 Compose 资源插件生成的入口同形，从网站下载同一批文件。 */
internal object Res {
    suspend fun readBytes(path: String): ByteArray = loadWebResource(path)
}
