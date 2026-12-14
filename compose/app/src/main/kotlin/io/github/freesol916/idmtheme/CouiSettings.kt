package io.github.freesol916.idmtheme

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.CouiPageColors
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.layout.Scaffold
import com.itos.coui.navigation.CouiNavigationItem
import com.itos.coui.navigation.NavigationBar
import com.itos.coui.segmentbutton.SegmentedControl
import com.itos.coui.slider.Slider
import com.itos.coui.switch.Switch
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiPresets
import com.itos.coui.theme.CouiTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 界面读写的配置快照，两个界面（COUI / Miuix）共用。 */
data class ThemeSettings(
    val follow: Boolean,
    val colorHex: String,
    val radiusDp: Int,
    val exponentN: Float,
    val amoled: Boolean,
)

internal const val AUTHOR_GITHUB = "https://github.com/Freesol916"
internal const val MODULE_REPO = "https://github.com/Xposed-Modules-Repo/io.github.freesol916.idmtheme"
internal const val AUTHOR_COOLAPK = "https://www.coolapk.com/u/3408570"
private const val RELEASE_API =
    "https://api.github.com/repos/Xposed-Modules-Repo/io.github.freesol916.idmtheme/releases/latest"

private val PRESETS = listOf(
    "#6750A4", "#7D5260", "#00696D", "#386A20",
    "#0061A4", "#8E4EC6", "#B3261E", "#4A5C92",
)

@Composable
fun CouiRoot(
    versionName: String,
    initial: ThemeSettings,
    onSaved: (ThemeSettings) -> Unit,
) {
    val dark = isSystemInDarkTheme()
    CouiTheme(
        darkTheme = dark,
        colorScheme = if (dark) CouiPresets.Dark else CouiPresets.Light,
    ) {
        val colors = CouiPageDefaults.themeColors()
        val pager = rememberPagerState(pageCount = { 2 })
        val scope = androidx.compose.runtime.rememberCoroutineScope()

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = colors.background,
            bottomBar = {
                BottomBar(
                    dark = dark,
                    selected = pager.currentPage,
                    onSelected = { index ->
                        scope.launch { pager.animateScrollToPage(index) }
                    },
                )
            },
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(colors.background),
            ) {
                HorizontalPager(
                    state = pager,
                    modifier = Modifier.fillMaxSize(),
                    beyondViewportPageCount = 1,
                ) { page ->
                    when (page) {
                        0 -> SettingsPage(
                            dark = dark,
                            versionName = versionName,
                            initial = initial,
                            onSaved = onSaved,
                        )

                        else -> AboutPage(dark = dark, versionName = versionName)
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomBar(dark: Boolean, selected: Int, onSelected: (Int) -> Unit) {
    val destinations = remember {
        listOf(
            CouiNavigationItem(
                title = "设置",
                icon = Icons.Outlined.Settings,
                selectedIcon = Icons.Filled.Settings,
            ),
            CouiNavigationItem(
                title = "关于",
                icon = Icons.Outlined.Info,
                selectedIcon = Icons.Filled.Info,
            ),
        )
    }
    if (android.os.Build.VERSION.SDK_INT >= 34) {
        NavigationBar(
            items = destinations,
            selectedIndex = selected.coerceIn(destinations.indices),
            onSelection = onSelected,
            dark = dark,
        )
    } else {
        SegmentedControl(
            modifier = Modifier.fillMaxWidth(),
            labels = destinations.map { it.title },
            selectedIndex = selected,
            onSelected = onSelected,
            dark = dark,
        )
    }
}

@Composable
private fun SettingsPage(
    dark: Boolean,
    versionName: String,
    initial: ThemeSettings,
    onSaved: (ThemeSettings) -> Unit,
) {
    val colors = CouiPageDefaults.themeColors()
    var state by remember { mutableStateOf(initial) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(top = 16.dp, bottom = 16.dp),
    ) {
        Column(Modifier.padding(horizontal = CouiPageDefaults.horizontalMargin)) {
            Text(
                text = stringResource(R.string.module_name),
                kind = CouiTextKind.HomeTitle,
                color = colors.title,
            )
            Text(
                text = "v$versionName · 仅作用于 1DM+",
                kind = CouiTextKind.ItemSummary,
                color = colors.summary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        Group(title = "配色", colors = colors) {
            Item(
                trailing = {
                    Switch(
                        checked = state.follow,
                        onCheckedChange = { state = state.copy(follow = it) },
                    )
                },
            ) {
                Text(text = "跟随壁纸动态取色", kind = CouiTextKind.ItemTitle, color = colors.title)
            }
            Divider()
            Item(
                summary = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PRESETS.forEach { preset ->
                            val selected = !state.follow &&
                                state.colorHex.equals(preset, ignoreCase = true)
                            ColorDot(
                                color = preset,
                                selected = selected,
                                onClick = {
                                    state = state.copy(follow = false, colorHex = preset)
                                },
                            )
                        }
                    }
                },
                trailing = {
                    Text(
                        text = if (state.follow) "自动" else state.colorHex,
                        kind = CouiTextKind.ItemValue,
                        color = colors.summary,
                    )
                },
            ) {
                Text(text = "自定义强调色", kind = CouiTextKind.ItemTitle, color = colors.title)
            }
        }

        Group(title = "圆角", colors = colors) {
            Item(
                summary = {
                    Slider(
                        value = state.radiusDp.toFloat(),
                        onValueChange = {
                            state = state.copy(radiusDp = it.toInt().coerceIn(0, 48))
                        },
                        valueRange = 0f..48f,
                        steps = 47,
                        showTickMarks = false,
                        dark = dark,
                    )
                },
                trailing = {
                    Text(text = "${state.radiusDp} dp", kind = CouiTextKind.ItemValue, color = colors.summary)
                },
            ) {
                Text(text = "半径", kind = CouiTextKind.ItemTitle, color = colors.title)
            }
            Divider()
            Item(
                summary = {
                    Slider(
                        value = state.exponentN,
                        onValueChange = {
                            state = state.copy(exponentN = kotlin.math.round(it * 10f) / 10f)
                        },
                        valueRange = 2f..8f,
                        steps = 11,
                        showTickMarks = false,
                        dark = dark,
                    )
                },
                trailing = {
                    val label = String.format("%.1f", state.exponentN)
                    Text(
                        text = if (kotlin.math.abs(state.exponentN - 4f) < 0.05f) "$label（G2）" else label,
                        kind = CouiTextKind.ItemValue,
                        color = colors.summary,
                    )
                },
            ) {
                Text(text = "曲率指数", kind = CouiTextKind.ItemTitle, color = colors.title)
            }
        }

        Group(title = null, colors = colors) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = CouiPageDefaults.rowPadding,
                        vertical = CouiPageDefaults.contentPadding,
                    ),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { onSaved(state) },
                    style = CouiButtonStyle.Primary,
                ) {
                    Text(text = "保存并应用", kind = CouiTextKind.Button)
                }
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { onSaved(state.copy(follow = true)) },
                    style = CouiButtonStyle.Secondary,
                ) {
                    Text(text = "跟随壁纸", kind = CouiTextKind.Button)
                }
            }
        }

    }
}

@Composable
private fun AboutPage(dark: Boolean, versionName: String) {
    val colors = CouiPageDefaults.themeColors()
    val context = LocalContext.current
    var checking by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }

    val open: (String) -> Unit = { url ->
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(top = 16.dp, bottom = 16.dp),
    ) {
        Column(Modifier.padding(horizontal = CouiPageDefaults.horizontalMargin)) {
            Text(text = "关于", kind = CouiTextKind.HomeTitle, color = colors.title)
            Text(
                text = "v$versionName",
                kind = CouiTextKind.ItemSummary,
                color = colors.summary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        Group(title = "作者", colors = colors) {
            Item(
                summary = { Text(text = AUTHOR_GITHUB, kind = CouiTextKind.ItemSummary, color = colors.summary) },
                onClick = { open(AUTHOR_GITHUB) },
            ) {
                Text(text = "GitHub", kind = CouiTextKind.ItemTitle, color = colors.title)
            }
            Divider()
            Item(
                summary = { Text(text = AUTHOR_COOLAPK, kind = CouiTextKind.ItemSummary, color = colors.summary) },
                onClick = { open(AUTHOR_COOLAPK) },
            ) {
                Text(text = "酷安 · 丁丁兄弟", kind = CouiTextKind.ItemTitle, color = colors.title)
            }
        }

        Group(title = "模块", colors = colors) {
            Item(
                summary = { Text(text = MODULE_REPO, kind = CouiTextKind.ItemSummary, color = colors.summary) },
                onClick = { open(MODULE_REPO) },
            ) {
                Text(text = "GitHub 仓库主页", kind = CouiTextKind.ItemTitle, color = colors.title)
            }
            Divider()
            Item(
                summary = {
                    Text(
                        text = result ?: "读取 GitHub Releases",
                        kind = CouiTextKind.ItemSummary,
                        color = colors.summary,
                    )
                },
                onClick = {
                    if (!checking) {
                        checking = true
                        result = "检查中…"
                    }
                },
            ) {
                Text(
                    text = if (checking) "检查更新中" else "检查更新",
                    kind = CouiTextKind.ItemTitle,
                    color = colors.title,
                )
            }
        }

        androidx.compose.runtime.LaunchedEffect(checking) {
            if (!checking) return@LaunchedEffect
            val latest = fetchLatestTag()
            result = when {
                latest.startsWith("err:") -> "检查失败：${latest.removePrefix("err:")}"
                latest.isEmpty() -> "检查失败：没有拿到版本号"
                latest == versionName -> "已是最新版本 $latest"
                else -> "发现新版本 $latest（点击仓库主页下载）"
            }
            checking = false
        }
    }
}

private suspend fun fetchLatestTag(): String = withContext(Dispatchers.IO) {
    runCatching {
        val conn = java.net.URL(RELEASE_API).openConnection() as java.net.HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.setRequestProperty("User-Agent", "idmtheme-updater")
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()
        Regex("\"tag_name\"\\s*:\\s*\"([^\"]+)\"").find(body)?.groupValues?.get(1)
            ?.substringAfter('-') ?: ""
    }.getOrElse { "err:" + (it.message ?: "网络错误") }
}

@Composable
private fun ColorDot(color: String, selected: Boolean, onClick: () -> Unit) {
    val c = runCatching { Color(android.graphics.Color.parseColor(color)) }
        .getOrElse { Color.Gray }
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(if (selected) 24.dp else 20.dp)
            .background(color = c, shape = CircleShape)
            .clickable(onClick = onClick),
    )
}
