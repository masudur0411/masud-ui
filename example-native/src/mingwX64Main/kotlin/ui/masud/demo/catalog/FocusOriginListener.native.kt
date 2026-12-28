// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.catalog

import ui.masud.nativewin.Win32PointerPressHooks

/** 按键由窗口级回调送达，这里只补指针按下。 */
internal fun installFocusOriginListener() {
    Win32PointerPressHooks.add(DesktopFocusOrigin::onPointerPress)
}
