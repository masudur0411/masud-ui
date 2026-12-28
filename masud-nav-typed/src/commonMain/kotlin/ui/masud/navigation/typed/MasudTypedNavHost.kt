// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.navigation.typed

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlinx.serialization.serializer
import ui.masud.navigation.LocalMasudPredictiveBack
import ui.masud.navigation.MasudNavDefaults
import ui.masud.navigation.MasudNavHost
import ui.masud.navigation.MasudNavSpec
import ui.masud.navigation.MasudPageTransition
import ui.masud.navigation.MasudScreenCorners

/** [MasudTypedNavHost] 的 entry 登记作用域。 */
public class MasudTypedScope @PublishedApi internal constructor() {
    @PublishedApi
    internal val registrations: ArrayList<MasudTypedRegistration<*>> = ArrayList()

    /**
     * 登记 key 类型 [T] 的页面内容。[transition] 是该类型页面的默认转场（null 走宿主默认）；
     * `push(key, transition)` 显式给的预设优先于这里的登记。
     */
    public inline fun <reified T : Any> entry(transition: MasudPageTransition? = null, noinline content: @Composable (T) -> Unit) {
        registrations += MasudTypedRegistration(serializer<T>(), transition) { key -> content(key as T) }
    }
}

/**
 * 用可序列化的类表示页面的导航，不需要拼接字符串路由。动画和返回与 `MasudNavHost` 相同。
 *
 * ```kotlin
 * @Serializable data object Home
 * @Serializable data class Album(val id: Long)
 *
 * val navigator = rememberMasudTypedNavigator(Home)
 * MasudTypedNavHost(navigator) {
 *     entry<Home> { HomePage(onOpen = { navigator.push(Album(it)) }) }
 *     entry<Album> { AlbumPage(it.id) }
 * }
 * ```
 *
 * @param navigator 保存页面列表，并用来打开和返回页面。
 * @param spec 打开和返回的动画参数。
 * @param corners 屏幕的圆角。传 `null` 时自动获取。
 * @param predictiveBack 返回手势是否实时跟随手指。
 * @param windowGlass 菜单和面板的玻璃是否取用整页画面。页面里有 `WebView` 等原生视图时传 `false`，否则部分设备会崩溃。
 * @param defaultTransition 默认的页面动画。
 * @param durationScale 动画时长的倍数，`2f` 表示放慢一倍。
 * @param fallback 恢复页面失败时显示的内容，例如应用升级后某个页面已经删除。传 `null` 时不显示。
 * @param entries 用 `entry` 设置每种页面的内容，同一种页面只能设置一次。
 */
@Composable
public fun MasudTypedNavHost(
    navigator: MasudTypedNavigator,
    modifier: Modifier = Modifier,
    spec: MasudNavSpec = MasudNavDefaults.spec(),
    corners: MasudScreenCorners? = null,
    predictiveBack: Boolean = LocalMasudPredictiveBack.current,
    windowGlass: Boolean = true,
    defaultTransition: MasudPageTransition = MasudNavDefaults.defaultTransition(),
    durationScale: Float = 1f,
    fallback: (@Composable (route: String) -> Unit)? = null,
    entries: MasudTypedScope.() -> Unit,
) {
    val registry = MasudTypedRegistry(MasudTypedScope().apply(entries).registrations)
    navigator.registry = registry
    MasudNavHost(
        navigator = navigator.masudNavigator,
        defaultTransition = defaultTransition,
        modifier = modifier,
        spec = spec,
        corners = corners,
        predictiveBack = predictiveBack,
        windowGlass = windowGlass,
        durationScale = durationScale,
        pageTransition = { route -> registry.transitionFor(route) },
    ) { route ->
        registry.Content(route, fallback)
    }
}
