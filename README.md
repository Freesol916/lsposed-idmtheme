# Monet 1dm+ · 1dm+ 莫奈取色（LSPosed / LibXposed API 102）

<p align="center">
  <a href="https://github.com/Freesol916/lsposed-idmtheme/releases/latest">
    <img alt="Release" src="https://img.shields.io/github/v/release/Freesol916/lsposed-idmtheme?style=for-the-badge&labelColor=0d1117&color=00e5ff&logo=github&logoColor=white">
  </a>
  <a href="https://github.com/Freesol916/lsposed-idmtheme/releases">
    <img alt="Downloads" src="https://img.shields.io/github/downloads/Freesol916/lsposed-idmtheme/total?style=for-the-badge&labelColor=0d1117&color=39ff88&logo=android&logoColor=white">
  </a>
  <a href="https://github.com/Xposed-Modules-Repo/io.github.freesol916.idmtheme">
    <img alt="LSPosed" src="https://img.shields.io/badge/LSPosed-API%20102-a855f7?style=for-the-badge&labelColor=0d1117">
  </a>
  <img alt="Target" src="https://img.shields.io/badge/1DM%2B-22d3ee?style=for-the-badge&labelColor=0d1117">
</p>

给「1DM+」(`idm.internet.download.manager.plus`) 一套 Material 3 Expressive 语义配色，
并把弹窗四角换成 G2 连续曲率（squircle）。全部逻辑在单个 LSPosed 模块里，
不用 RRO、不用 KSU 模块。

## 下载

从 [Releases](https://github.com/Freesol916/lsposed-idmtheme/releases/latest) 拿最新 APK，
或在 LSPosed 仓库里直接搜索模块名（`idm+动态莫奈取色模块`）。

### 1.3.4

- 深色模式自动反色：正文改为浅色 `on_surface`、进度行改用深色 `primary_container`、Tab 未选中文字用 `on_surface_variant`，修复黑字黑底、行底色过亮、加号不显示。

### 1.3.0（模块名改为「1dm+莫奈取色」/ `Monet 1dm+`）

- 设置界面整体改用 **COUI-Kit**（ColorOS 凝光视效）：分组卡片、开关、滑条、胶囊按钮，
  底部悬浮胶囊导航（设置 / 关于），系统栏沉浸式。
- 新增 **关于页**：作者 GitHub、酷安、模块仓库主页，以及「检查更新」（读 GitHub Releases）。
- 移除没有实际作用的 AMOLED 开关。
- 需要 Android 12+ 才能使用新界面；Android 10/11 仍走旧界面。
- 设置与关于支持**左右滑动切换**，底部导航同步跟随。

## 产物

- `idmtheme-signed.apk` — 已签名模块（包名 `com.dsh.idmtheme`）
- 密钥：`build/dsh.jks`（口令 `dshmodule`，仅测试用，正式发布请换自己的）

## 环境实测（这台机器）

| 项 | 值 |
|---|---|
| 设备 | OnePlus PJD110，Android 17（SDK 37），ColorOS 17 |
| 屏幕 | 物理 1440×3168 @ 640dpi，覆盖后 1080×2376 @ **480dpi** |
| 换算 | 1dp = 3px；24dp = **72px** |
| Root | KSU Next，`su` 身份 `u:r:ksu:s0` |
| Xposed | LSPosed v2.2.1 (7943)，配置在 `/data/adb/lspd/config/modules_config.db` |
| 目标 | 1DM+ 18.2 (versionCode 30249)，targetSdk 34 |

## 模块结构

```
META-INF/xposed/module.prop     minApiVersion=102 targetApiVersion=102 staticScope=true
META-INF/xposed/java_init.list  com.dsh.idmtheme.IdmThemeModule
META-INF/xposed/scope.list      idm.internet.download.manager.plus
```

入口类 `IdmThemeModule extends io.github.libxposed.api.XposedModule`，
在 `onPackageReady` 里注册 hook（LibXposed API 102，无 meta-data）。

## 实现要点

### 配色

`ThemeHooks` 同时 hook 五条取色路径，任一命中即返回语义色，未命中一律
`chain.proceed()` 原样返回，不抛异常：

- `Resources#getColor(int)` / `(int, Theme)`
- `Resources#getColorStateList(int)` / `(int, Theme)`
- `TypedArray#getColor(int,int)` / `getColorStateList(int[, ColorStateList])`（inflate 主路径）
- `Resources.Theme#resolveAttribute(int, TypedValue, boolean)`

颜色全部来自 `android.R.color.system_*`（编译期常量，`javap` 已验证存在，dex 内联），
按 `uiMode` 选 `_light` / `_dark`。映射表的主键是 `aapt2 dump resources` 得到的固定资源 ID，
另外带一层「资源名 / 品牌色值」兜底，覆盖同一套配色在其它主题里的拷贝。

自定义取色：`SettingsActivity` 写模块自己的 SharedPreferences，
`ConfigProvider`（exported、无 permission、只读）通过 `ContentResolver.call` 暴露给目标进程；
目标侧 `RemoteConfig` 每次取色都读，带 1 秒缓存。工具栏颜色会做亮度补偿
（`Color.HSVToColor` 逐步压低明度，直到与白字对比度 ≥ 4.5）。

### 弹窗圆角

`Dialog#show` hook，严格按实测时序：

1. 调用**前**：`window.setBackgroundDrawable(SquircleDrawable)` + decor 16dp inset
2. 调用**后**：`decor.post()`（再加一帧 `postDelayed(96ms)`）再 BFS 遍历视图树，
   找最外层实色背景视图替换成 `SquircleDrawable`；
   深度上限 14，跳过 MATCH_PARENT×MATCH_PARENT 的全屏窗口。

`SquircleDrawable` 用参数方程 `x = R·|cos t|^0.5`、`y = R·|sin t|^0.5`（即 n=4 超椭圆）
逐点连成 Path，每角 40 段，`ANTI_ALIAS` 填充。

理论内缩量（R=72px，距底边 dy）：

| dy | 理论 | 判据 |
|---|---|---|
| 6px | 19.0 | ≈18 |
| 12px | 10.9 | ≈11 |
| 24px | 3.9 | ≈4 |

若量到 43/32/18，说明画的是圆弧，不合格。

## 构建

```bash
./build.sh
```

不用 Gradle：`aapt2 compile/link` + `javac --release 11` + `d8` + `zipalign` + `apksigner`。
注意本机 `aapt2` 是 Debian 2.19，只能加载 **API ≤ 32** 的 `android.jar`，
所以 link 用 `sdk/android-12/android.jar`，编译 Java 用 `sdk/android-36/android.jar`。

## 安装与启用

1. `pm install -r idmtheme-signed.apk`
2. LSPosed 管理器里启用「1DM+ 动态配色」（staticScope，作用域已固定为 1DM+）
3. 强制停止 1DM+ 再打开

停用模块并重启 1DM+ 即完全复原：没有改任何系统文件，也没有 RRO。

## v2 修复：补上 Drawable 取色路径

截图实测（1080×2376）显示只有状态栏变了色，工具栏/Tab 条/列表底色/FAB 还是原版：
工具栏 `#5e35b1`、列表底 `#dddddd`、状态栏 `#7c5260`（这个是改到了的）。

原因：布局里 `android:background="@color/primary"` 这类属性走的是
`Resources#loadDrawable(TypedValue, id, Theme)` → `ColorDrawable`，
不经过 `getColor` / `TypedArray`，所以之前的 hook 全部落空。

v2 新增：

- hook `Resources#loadDrawable(TypedValue,int,Theme)`、`getDrawable(int[,Theme])`，
  对 `ColorDrawable` / `GradientDrawable` / `Layer` / `State` / `Ripple` / `Inset` / `Clip`
  递归重上色；
- `Palette.mapDrawableColor()`：先按资源 ID → 再按品牌色值 → 再按中性底色
  （`#ffffff/#fafafa/#f5f5f5/#efefef/#eeeeee/#dddddd/#303030/#424242` → surface 系列）；
- hook `Window#setStatusBarColor` / `setNavigationBarColor`；
- 补 ID：`color/ddd`(0x7f06006e)、`color/efefef`(0x7f0600ba)、
  `cardview_light/dark_background`、`divider`、`tabNotSelected`(0x7f0603aa → on_primary)；
- Tab 指示条与未选中文字改映射到 `on_primary`（原来错映射成 primary，紫底紫字）；
- 未命中的取色会以 `MISS getColor/drawable id=0x... name=... value=#...` 打一次日志
  （每个 ID 只打一次，上限 300），便于用 `logcat -s IdmTheme` 补齐映射表。

## v3/v4/v5 迭代记录（真机实测）

- v3：`Resources#loadDrawable` 在 Android 14+ 是隐藏 API，`getMethod` 抛
  `NoSuchMethodException`，导致整条 install 中断。改成公开的
  `TypedArray#getDrawable` / `getDrawableForDensity` / `Resources#getDrawable`，
  并用 `TypedArray#getResourceId` 反查资源 ID；每支 hook 独立 try/catch。
  效果：工具栏、Tab 条、FAB 从原版 `#5e35b1` 变成动态主色 `#4c5e8b`，
  Tab 未选中文字从 `#999999` 变成 `#bfc4d8`，选中文字 `#f9f8ff`。
- v4：补 `View#setBackgroundColor` / `setBackground` / `setBackgroundDrawable`。
- v5：列表底色 `#dddddd` 仍在。该色不来自任何布局的 `@color`/`?attr`
  （全量扫过 418 个 layout），判断是窗口背景（`Window#setBackgroundDrawable`）。
  补 hook：`Window#setBackgroundDrawable`、`PhoneWindow#setBackgroundDrawable`、
  以及 `View#onAttachedToWindow` 兜底校正一次背景。

## v16 实测结果（1080×2376 @480dpi，动态主色 #4c5e8b）

| 元素 | 改前 | 改后 |
|---|---|---|
| 状态栏 | #5e35b1 | #4c5e8b |
| 工具栏 | #5e35b1 | #4c5e8b |
| Tab 条底色 | #5e35b1 | #4c5e8b |
| Tab 选中/未选中文字 | — | #f9f8ff / #bfc4d8 |
| 列表底色 | #dddddd | #faf8fe (surface) |
| 弹窗卡片 | #ffffff | #e7e7f1 (surface_container_high) |
| 分割线 | #dddddd | #b0b1bc (outline_variant) |
| FAB | 原版紫 | #4c5e8b |

圆角像素实测（R=72px，距底边）：

| dy | 实测 | 超椭圆 n=4 理论 | 圆弧理论 |
|---|---|---|---|
| 6px | 19 | 19.0 | 43.2 |
| 12px | 11 | 10.9 | 32.2 |
| 24px | 4 | 3.9 | 18.3 |

→ 3 个点全部命中超椭圆，不是圆弧。

## 关键坑位记录

1. `Resources#loadDrawable` 是隐藏 API，Android 14+ `getMethod` 抛
   `NoSuchMethodException`；必须用 `TypedArray#getDrawable` + `TypedArray#getResourceId`。
2. 列表底色 `#dddddd` 既不在任何 layout/颜色资源里，也不是位图，而是
   `ERecyclerView` 的行 `ProgressView` 自绘时 `Paint.setColor(#dddddd)`。
   只能 hook `Paint#setColor` 并按精确值映射（`PAINT_NEUTRAL`）。
3. `Window#setStatusBarColor` 是 abstract，hook 会抛 `Cannot hook abstract methods`。
4. Material Components 的 `MaterialShapeDrawable` 需要反射 `getFillColor/setFillColor`。
5. 漫延排查时用 `View` 挂载/`ViewGroup.addView` 打一次性视图树日志最有效。

## 圆角曲率滑块（默认 24dp，限位 0–48dp）

单滑块调节弹窗圆角半径，曲线仍是 G2 超椭圆（n=4），只改半径不改形状族。

| 半径 | 实测内缩 dy6/12/24 | 理论（超椭圆） |
|---|---|---|
| 8dp (24px) | 2 / 1 / 0 | 2.2 / 0.4 / 0 |
| 24dp (72px) | 19 / 11 / 4 | 19.0 / 10.9 / 3.9 |
| 40dp (120px) | 41 / 28 / 15 | 41.0 / 28.0 / 15.0 |

配置链路：设置页滑块 → SharedPreferences → 定向广播 `com.dsh.idmtheme.CONFIG`
→ 目标进程接收并落盘到自己的 cache → 弹窗创建时读取。

## v1.0 发布记录

- 包名 / 应用 ID：`io.github.freesol916.idmtheme`
- 已发布：`Xposed-Modules-Repo/io.github.freesol916.idmtheme`，Release tag `1-1.0`
- 全 hook 使用 `ExceptionMode.PROTECTIVE`，hook 内部异常只记日志、不再让目标应用崩溃

## v1.1：Miuix 界面重构

设置页从纯 Java 重写为 **Compose + Miuix**（`top.yukonga.miuix.kmp:miuix-ui:0.9.0`），
HyperOS 观感：大标题、分组卡片、Miuix 滑块与开关。

- APK 体积：36 KB → **2.0 MB**（R8 压缩后；未压缩 19 MB）
- hook 逻辑完全不变，仍为 Java，颜色/圆角行为一致
- 真机验证：滑块 24dp、保存自定义色 → 1DM+ 工具栏变 `#6750a4`；
  点「恢复跟随壁纸」→ 回到动态色 `#4c5e8b`

构建链（都在本机 arm64 上跑通，可复现）：

| 组件 | 版本 |
|---|---|
| Gradle | 8.14.3（腾讯镜像） |
| AGP | 8.13.2（阿里云 google 镜像） |
| Kotlin / Compose 编译器 | 2.4.21 |
| Compose Multiplatform | 1.10.3 |
| Miuix | 0.9.0 |

踩坑记录：

1. `compileSdk` 需要 36，但本机 `aapt2`（Debian 2.19）读不了新格式的 `android.jar`，
   所以把 `platforms/android-36/android.jar` 换成 API 32 的 jar。
2. API 32 的 `android.R.color` 还没有 `system_primary_light` 这些语义令牌，
   于是从 API 36 的 jar 导出常量，生成 `SysColors.java`（值相同，仍是编译期常量）。
3. Miuix 的 3 个 aar 声明 `minCompileSdk=37`，本地建了
   `patched-repo/` 把这 3 个 aar 的元数据改成 36 再离线解析。
4. AGP 会把 `aapt2` 从 Maven 拉 linux-x86_64 版本跑不了，用
   `android.aapt2FromMavenOverride=/usr/bin/aapt2` 指向本机 arm64 版本。
