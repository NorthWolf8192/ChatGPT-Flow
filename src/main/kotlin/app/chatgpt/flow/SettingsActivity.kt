package app.chatgpt.flow

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardListGroup
import io.github.suqi8.coui.kmp.basic.CardListGroupScope
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.PreferenceCategory
import io.github.suqi8.coui.kmp.preference.RadioButtonPreference
import io.github.suqi8.coui.kmp.preference.SliderPreference
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.darkColorScheme
import io.github.suqi8.coui.kmp.theme.lightColorScheme
import kotlin.math.roundToInt

class SettingsActivity : ComponentActivity() {
    private enum class Page(val title: String) {
        HOME("流光背景"), THEMES("背景主题"), GLASS("磨砂材质"), EDGES("边缘与键盘"), ABOUT("关于"),
    }

    private lateinit var prefs: SharedPreferences
    private lateinit var settingsSync: SettingsSync
    private val launcher get() = ComponentName(this, "app.chatgpt.flow.MainActivity")
    private var values by mutableStateOf<Map<String, *>>(emptyMap<String, Any>())
    private var launcherHidden by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        prefs = getSharedPreferences(SettingsProvider.PREFS, MODE_PRIVATE)
        PreferenceMigration.importOnce(this, prefs)
        settingsSync = SettingsSync.connect(prefs)
        values = prefs.all
        launcherHidden = isLauncherHidden()
        setContent {
            val dark = isSystemInDarkTheme()
            COUITheme(colors = if (dark) darkColorScheme() else lightColorScheme()) {
                Settings(dark)
            }
        }
    }

    @Composable
    private fun Settings(dark: Boolean) {
        var page by rememberSaveable { mutableStateOf(Page.HOME) }
        val pages = rememberSaveableStateHolder()
        BackHandler(enabled = page != Page.HOME) { page = Page.HOME }
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                val direction = if (targetState == Page.HOME) SlideDirection.Right else SlideDirection.Left
                (slideIntoContainer(direction, tween(230)) + fadeIn(tween(190))) togetherWith
                    (slideOutOfContainer(direction, tween(230)) + fadeOut(tween(190)))
            },
            label = "Settings navigation",
        ) { screen ->
            pages.SaveableStateProvider(screen.name) {
                val behavior = COUIScrollBehavior()
                Scaffold(
                    modifier = Modifier.fillMaxSize().nestedScroll(behavior.nestedScrollConnection),
                    topBar = {
                        TopAppBar(
                            title = screen.title,
                            scrollBehavior = behavior,
                            navigationIcon = {
                                if (screen != Page.HOME) BackButton { page = Page.HOME }
                            },
                        )
                    },
                ) { insets ->
                    Box(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets)) {
                        Column(
                            Modifier.align(Alignment.TopCenter).widthIn(max = 660.dp).fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        ) {
                            when (screen) {
                                Page.HOME -> Home(dark, navigate = { page = it })
                                Page.THEMES -> Themes(dark)
                                Page.GLASS -> Glass(dark)
                                Page.EDGES -> Edges()
                                Page.ABOUT -> About()
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun BackButton(onClick: () -> Unit) {
        val ink = COUITheme.colorScheme.labelPrimary
        IconButton(onClick, modifier = Modifier.semantics { contentDescription = "返回" }) {
            Canvas(Modifier.size(24.dp)) {
                val stroke = 2.dp.toPx()
                val tip = Offset(size.width * .26f, center.y)
                drawLine(ink, tip, Offset(size.width * .78f, center.y), stroke, StrokeCap.Round)
                drawLine(ink, tip, Offset(size.width * .48f, size.height * .28f), stroke, StrokeCap.Round)
                drawLine(ink, tip, Offset(size.width * .48f, size.height * .72f), stroke, StrokeCap.Round)
            }
        }
    }

    @Composable
    private fun Home(dark: Boolean, navigate: (Page) -> Unit) {
        val theme = currentTheme()
        Preview(dark, 181)
        Spacer(Modifier.height(12.dp))
        PreferenceCard {
            item { Toggle("启用背景", "在 ChatGPT 中显示选定主题", "enabled", true) }
        }
        PreferenceCategory("外观设置")
        PreferenceCard {
            item { ArrowPreference("背景主题", summary = theme.title, onClick = { navigate(Page.THEMES) }) }
            item { ArrowPreference("磨砂材质", summary = "控件、输入框与侧栏", onClick = { navigate(Page.GLASS) }) }
            item { ArrowPreference("边缘与键盘", summary = "滚动渐隐和键盘背板", onClick = { navigate(Page.EDGES) }) }
        }
        PreferenceCategory("模块")
        PreferenceCard {
            item {
                SwitchPreference(
                    checked = launcherHidden,
                    onCheckedChange = ::updateLauncherHidden,
                    title = "隐藏桌面图标",
                    summary = "隐藏后可从 LSPosed 的模块列表打开设置",
                )
            }
            item { ArrowPreference("关于", summary = BuildInfo.VERSION, onClick = { navigate(Page.ABOUT) }) }
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = ::launchChatGPT, modifier = Modifier.fillMaxWidth()) {
            Text("打开 ChatGPT")
        }
    }

    @Composable
    private fun Themes(dark: Boolean) {
        val theme = currentTheme()
        val supportsMiuix = Build.VERSION.SDK_INT >= 33
        Preview(dark, 210)
        PreferenceCategory("选择背景")
        PreferenceCard {
            item {
                RadioButtonPreference(
                    title = BackgroundTheme.CLASSIC.title,
                    summary = "深蓝紫和粉白淡紫，速度与强度可调",
                    selected = theme == BackgroundTheme.CLASSIC,
                    onClick = { save { putInt(BackgroundTheme.KEY, BackgroundTheme.CLASSIC.id) } },
                )
            }
            item {
                RadioButtonPreference(
                    title = BackgroundTheme.MIUIX.title,
                    summary = if (supportsMiuix) "Miuix 关于页的原版背景" else "需要 Android 13 或更新版本",
                    selected = theme == BackgroundTheme.MIUIX,
                    enabled = supportsMiuix,
                    onClick = { save { putInt(BackgroundTheme.KEY, BackgroundTheme.MIUIX.id) } },
                )
            }
        }
        PreferenceCategory("动画参数")
        PreferenceCard {
            item { Slider("流动速度", theme.speedKey, BackgroundTheme.DEFAULT_SPEED, 1..100) }
            item { Slider("色彩强度", theme.strengthKey, theme.defaultStrength, 0..100, "%") }
            if (theme == BackgroundTheme.MIUIX) {
                item {
                    ArrowPreference("恢复 Miuix 原版参数", summary = "速度 55 · 强度 100%", onClick = {
                        save { remove(theme.speedKey).remove(theme.strengthKey) }
                    })
                }
            }
        }
    }

    @Composable
    private fun Glass(dark: Boolean) {
        Preview(dark, 163)
        PreferenceCategory("磨砂设置")
        PreferenceCard {
            item { Toggle("控件磨砂", "按钮、输入框、侧栏和菜单", "glass_enabled", true) }
            item { Slider("模糊半径", "glass_blur", 22, 0..60, " dp") }
            item { Slider("材质底色浓度", "glass_tint", 38, 0..100, "%") }
        }
    }

    @Composable
    private fun Edges() {
        PreferenceCategory("边缘材质")
        PreferenceCard {
            item { Toggle("原阴影区域磨砂", "滚动边缘沿用磨砂设置中的半径和底色浓度", "footer_frosted", true) }
        }
        PreferenceCategory("键盘")
        PreferenceCard {
            item { Toggle("移除键盘黑色遮罩", "适用于支持透明效果的键盘，开启后重新展开键盘", "ime_compat", false) }
        }
    }

    @Composable
    private fun About() {
        PreferenceCategory("ChatGPT Flow")
        PreferenceCard {
            item { ProjectLink("作者", "NorthWolf8192", "https://github.com/NorthWolf8192") }
            item { BasicComponent(title = "模块版本", summary = BuildInfo.VERSION) }
            item { ProjectLink("支持的 ChatGPT 构建", null, "$PROJECT#兼容性") }
            item { ProjectLink("GitHub 项目", null, PROJECT) }
        }
        PreferenceCategory("特别鸣谢")
        PreferenceCard {
            item { ProjectLink("COUI", "模块设置界面 · Apache 2.0", "https://github.com/suqi8/coui") }
            item { ProjectLink("Miuix", "OS3 背景着色器和配色预设 · Apache 2.0", "https://github.com/compose-miuix-ui/miuix") }
            item { ProjectLink("libxposed API", "现代 Xposed 模块接口", "https://github.com/libxposed/api") }
            item { ProjectLink("libxposed Service", "外观设置同步和框架通信", "https://github.com/libxposed/service") }
            item { ProjectLink("LSPosed", "模块运行框架", "https://github.com/LSPosed/LSPosed") }
        }
    }

    @Composable
    private fun ProjectLink(title: String, summary: String?, url: String) {
        ArrowPreference(title, summary = summary, onClick = { launch(Intent(Intent.ACTION_VIEW, Uri.parse(url))) })
    }

    @Composable
    private fun PreferenceCard(content: CardListGroupScope.() -> Unit) {
        Card(modifier = Modifier.fillMaxWidth(), insideMargin = PaddingValues(0.dp)) {
            CardListGroup(content = content)
        }
    }

    @Composable
    private fun Preview(dark: Boolean, height: Int) {
        val appearance = remember(values) { SettingsProvider.snapshot(prefs) }
        Card(modifier = Modifier.fillMaxWidth(), insideMargin = PaddingValues(0.dp)) {
            AndroidView(
                factory = { context -> ThemePreview(context) },
                modifier = Modifier.fillMaxWidth().height(height.dp),
                update = { view -> view.updateAppearance(dark, appearance) },
            )
        }
    }

    @Composable
    private fun Toggle(title: String, summary: String, key: String, fallback: Boolean) {
        SwitchPreference(
            checked = values[key] as? Boolean ?: fallback,
            onCheckedChange = { checked -> save { putBoolean(key, checked) } },
            title = title,
            summary = summary,
        )
    }

    @Composable
    private fun Slider(title: String, key: String, fallback: Int, range: IntRange, unit: String = "") {
        val value = (values[key] as? Int ?: fallback).coerceIn(range)
        SliderPreference(
            title = title,
            value = value.toFloat(),
            valueText = "$value$unit",
            valueRange = range.first.toFloat()..range.last.toFloat(),
            showKeyPoints = false,
            onValueChange = { next ->
                val rounded = next.roundToInt().coerceIn(range)
                if (rounded != (values[key] as? Int ?: fallback)) save { putInt(key, rounded) }
            },
        )
    }

    private fun currentTheme(): BackgroundTheme =
        BackgroundTheme.resolve(values[BackgroundTheme.KEY] as? Int ?: 0, Build.VERSION.SDK_INT)

    private fun save(edit: SharedPreferences.Editor.() -> Unit) {
        prefs.edit().apply(edit).apply()
        values = prefs.all
        settingsSync.publish()
        contentResolver.notifyChange(SettingsProvider.URI, null)
    }

    private fun isLauncherHidden(): Boolean =
        when (packageManager.getComponentEnabledSetting(launcher)) {
            PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> false
            else -> true
        }

    private fun updateLauncherHidden(hidden: Boolean) {
        try {
            val state = if (hidden) PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                else PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
            packageManager.setComponentEnabledSetting(launcher, state, PackageManager.DONT_KILL_APP)
        } catch (_: IllegalArgumentException) {
            toast("无法更改桌面图标状态")
        } catch (_: SecurityException) {
            toast("无法更改桌面图标状态")
        }
        launcherHidden = isLauncherHidden()
    }

    private fun launchChatGPT() {
        val intent = packageManager.getLaunchIntentForPackage("com.openai.chatgpt")
        if (intent == null) toast("未找到 ChatGPT") else launch(intent)
    }

    private fun launch(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            toast("找不到可打开此页面的应用")
        }
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    private companion object {
        const val PROJECT = "https://github.com/NorthWolf8192/ChatGPT-Flow"
    }
}
