// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.nativewin

import ui.masud.demo.runDemo
import ui.masud.demo.runPageSweep

fun main(args: Array<String>) {
    val check = args.firstOrNull { it.startsWith("--verify-") }
    val output = check?.substringAfter('=')?.trim('"').orEmpty()
    when (check?.substringBefore('=')) {
        "--verify-window" -> runWindowCheck(output)
        "--verify-ime" -> runImeCheck(output)
        "--verify-frame" -> runFrameCheck(output)
        "--verify-scroll" -> runScrollCheck(output)
        "--verify-pointer" -> runPointerCheck(output)
        "--verify-motion" -> runMotionCheck(output)
        "--verify-pages" -> runPageSweep(output)
        else -> runDemo(args)
    }
}
