package io.github.freesol916.idmtheme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Miuix（Compose Multiplatform）重构的设置界面。
 * 只负责界面与配置写入；hook 逻辑仍由 Java 侧的 ThemeHooks / DialogHooks 完成。
 */
class SettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 沉浸式：内容延伸到状态栏/导航栏下，系统栏透明，由页面自绘背景
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
        @Suppress("DEPRECATION")
        run {
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
        }
        val nightMask = resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK
        val isNight = nightMask == android.content.res.Configuration.UI_MODE_NIGHT_YES
        val controller = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = !isNight
        controller.isAppearanceLightNavigationBars = !isNight
        val sp = getSharedPreferences(ConfigProvider.PREF, MODE_PRIVATE)
        val initial = ThemeSettings(
            follow = sp.getBoolean(ConfigProvider.KEY_FOLLOW, true),
            colorHex = run {
                val saved = sp.getInt(ConfigProvider.KEY_COLOR, 0)
                if (saved == 0) "#6750A4" else String.format("#%06X", saved and 0xFFFFFF)
            },
            radiusDp = sp.getInt("radius10", 240) / 10,
            exponentN = sp.getInt("n10", 40) / 10f,
            amoled = sp.getBoolean("amoled", false),
        )
        val version = runCatching {
            packageManager.getPackageInfo(packageName, 0).versionName
        }.getOrNull() ?: "1.2.1"

        setContent {
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                // Android 12+：COUI-Kit 界面
                CouiRoot(versionName = version, initial = initial) { saved ->
                    if (saved.follow) {
                        saveFollow(saved.radiusDp, saved.exponentN, saved.amoled)
                    } else {
                        save(saved.colorHex, false, saved.radiusDp, saved.exponentN, saved.amoled)
                    }
                }
            } else {
                // Android 10/11：保留原 Miuix 界面
                MiuixTheme {
                    SettingsScreen()
                }
            }
        }
    }

    @Composable
    private fun SettingsScreen() {
        val sp = getSharedPreferences(ConfigProvider.PREF, MODE_PRIVATE)
        var radiusDp by remember { mutableIntStateOf(sp.getInt("radius10", 240) / 10) }
        var exponentN by remember { mutableFloatStateOf(sp.getInt("n10", 40) / 10f) }
        var amoled by remember { mutableStateOf(sp.getBoolean("amoled", false)) }
        var follow by remember { mutableStateOf(sp.getBoolean(ConfigProvider.KEY_FOLLOW, true)) }
        var hex by remember {
            val saved = sp.getInt(ConfigProvider.KEY_COLOR, 0)
            mutableStateOf(if (saved == 0) "#6750A4" else String.format("#%06X", saved and 0xFFFFFF))
        }

        Scaffold {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "1DM+ 动态配色",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "作用域：idm.internet.download.manager.plus\n保存后直接推送给正在运行的 1DM+",
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 6.dp, bottom = 8.dp),
                )

                SmallTitle(text = "弹窗圆角曲率")
                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(text = "半径", fontWeight = FontWeight.Medium)
                            Text(text = "$radiusDp dp")
                        }
                        Slider(
                            value = radiusDp / 48f,
                            onValueChange = { v -> radiusDp = (v * 48f).toInt().coerceIn(0, 48) },
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        Text(
                            text = "范围 0–48dp · 默认 24dp · 当前 $radiusDp dp",
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )

                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(text = "曲率指数 n", fontWeight = FontWeight.Medium)
                            Text(text = String.format("%.1f", exponentN) + (if (kotlin.math.abs(exponentN - 4f) < 0.05f) "（G2）" else ""))
                        }
                        Slider(
                            value = (exponentN - 2f) / 6f,
                            onValueChange = { v ->
                                val n = 2f + v * 6f
                                exponentN = kotlin.math.round(n * 10f) / 10f
                            },
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        Text(
                            text = "范围 2.0–8.0 · 默认 4.0（G2 超椭圆）· 2 = 圆弧，越大越方",
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }

                SmallTitle(text = "配色")
                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(text = "跟随壁纸动态配色", fontWeight = FontWeight.Medium)
                                Text(text = "使用系统 M3 Expressive 语义令牌", fontSize = 12.sp)
                            }
                            Switch(checked = follow, onCheckedChange = { follow = it })
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(text = "AMOLED 纯黑", fontWeight = FontWeight.Medium)
                                Text(text = "深色模式下 surface 压到纯黑", fontSize = 12.sp)
                            }
                            Switch(checked = amoled, onCheckedChange = { amoled = it })
                        }

                        Spacer(Modifier.height(12.dp))
                        Text(text = "自定义颜色（#RRGGBB）", fontWeight = FontWeight.Medium)
                        top.yukonga.miuix.kmp.basic.TextField(
                            value = hex,
                            onValueChange = { hex = it.take(7) },
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            singleLine = true,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(
                                "#6750A4", "#7D5260", "#00696D", "#386A20",
                                "#0061A4", "#8E4EC6", "#B3261E", "#4A5C92",
                            ).forEach { preset ->
                                val c = parseColor(preset)
                                top.yukonga.miuix.kmp.basic.Surface(
                                    color = Color(c),
                                    modifier = Modifier.size(32.dp),
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                                    onClick = {
                                        hex = preset
                                        follow = false
                                    },
                                ) {}
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            TextButton(
                                text = "保存并应用",
                                onClick = {
                                    save(hex, follow, radiusDp, exponentN, amoled)
                                },
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                text = "恢复跟随壁纸",
                                onClick = {
                                    follow = true
                                    saveFollow(radiusDp, exponentN, amoled)
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    private fun save(hex: String, follow: Boolean, radiusDp: Int, exponentN: Float, amoled: Boolean) {
        val color = parseColor(hex)
        if (color == 0) return
        getSharedPreferences(ConfigProvider.PREF, MODE_PRIVATE).edit()
            .putBoolean(ConfigProvider.KEY_FOLLOW, false)
            .putInt(ConfigProvider.KEY_COLOR, color)
            .putInt("radius10", radiusDp * 10)
            .putInt("n10", Math.round(exponentN * 10))
            .putBoolean("amoled", amoled)
            .apply()
        pushConfig(false, color, radiusDp, exponentN, amoled)
    }

    private fun saveFollow(radiusDp: Int, exponentN: Float, amoled: Boolean) {
        getSharedPreferences(ConfigProvider.PREF, MODE_PRIVATE).edit()
            .putBoolean(ConfigProvider.KEY_FOLLOW, true)
            .putInt("radius10", radiusDp * 10)
            .putInt("n10", Math.round(exponentN * 10))
            .putBoolean("amoled", amoled)
            .apply()
        pushConfig(true, 0, radiusDp, exponentN, amoled)
    }

    private fun pushConfig(follow: Boolean, color: Int, radiusDp: Int, exponentN: Float, amoled: Boolean) {
        try {
            val i = android.content.Intent("io.github.freesol916.idmtheme.CONFIG")
            i.setPackage("idm.internet.download.manager.plus")
            i.putExtra("follow", follow)
            i.putExtra("color", color)
            i.putExtra("radius10", radiusDp * 10)
            i.putExtra("n10", Math.round(exponentN * 10))
            i.putExtra("amoled", amoled)
            sendBroadcast(i)
        } catch (_: Throwable) {
        }
    }

    private fun parseColor(s: String): Int = try {
        val t = if (s.startsWith("#")) s else "#$s"
        if (t.length != 7) 0 else android.graphics.Color.parseColor(t)
    } catch (_: Throwable) {
        0
    }
}
