package io.github.freesol916.idmtheme;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.util.TypedValue;

/**
 * Material 3 Expressive 语义令牌解析 + 1DM+ 资源 ID 映射表。
 *
 * 颜色全部来自 SysColors.system_* 语义层（编译期常量，内联进 dex），
 * 不使用旧的 system_accent1_* tonal 调色板，也不用 getIdentifier 反射。
 */
public final class Palette {

    // ---- 语义角色 ----
    public static final int ROLE_PRIMARY = 1;
    public static final int ROLE_ON_PRIMARY = 2;
    public static final int ROLE_PRIMARY_CONTAINER = 3;
    public static final int ROLE_ON_PRIMARY_CONTAINER = 4;
    public static final int ROLE_SECONDARY = 5;
    public static final int ROLE_TERTIARY = 6;
    public static final int ROLE_SURFACE = 7;
    public static final int ROLE_SURFACE_LOW = 8;
    public static final int ROLE_SURFACE_HIGH = 9;
    public static final int ROLE_ON_SURFACE = 10;
    public static final int ROLE_ON_SURFACE_VARIANT = 11;
    public static final int ROLE_OUTLINE_VARIANT = 12;
    public static final int ROLE_ERROR = 13;
    public static final int ROLE_TOOLBAR = 14;

    // 1DM+ 反编译 public.xml 得到的固定资源 ID（编译期写死）
    private static final int C_ACCENT = 0x7f060019;
    private static final int C_ACCENT_COLOR = 0x7f06001a;
    private static final int C_PRIMARY = 0x7f060377;
    private static final int C_PRIMARY_DARK = 0x7f06037a;
    private static final int C_TEAL = 0x7f0600c4;            // color/ff80cbc4
    private static final int C_HIGHLIGHT_TEXT_DARK = 0x7f0600cb; // color/highlighted_text_material_dark
    private static final int C_DEEP_TEAL_200 = 0x7f06028e;     // color/material_deep_teal_200
    private static final int C_BACKGROUND = 0x7f060024;
    private static final int C_BACKGROUND_DARK = 0x7f060025;
    private static final int C_DRAWER_BG = 0x7f0600b7;
    private static final int C_DRAWER_BG_DARK = 0x7f0600b8;
    private static final int C_DARK_LINK = 0x7f060068;
    private static final int C_TAB_INDICATOR = 0x7f0603a9;
    private static final int C_PROGRESS_DARK = 0x7f060383;
    private static final int C_PROGRESS_LIGHT = 0x7f060385;
    private static final int C_PROGRESS_ERROR = 0x7f060384;
    private static final int C_BUTTON_COLOR = 0x7f06004a;
    private static final int C_BRAND_4162F1 = 0x7f06005c;
    private static final int C_DDD = 0x7f06006e;              // color/ddd 列表底色
    private static final int C_EFEFEF = 0x7f0600ba;
    private static final int C_CARDVIEW_LIGHT = 0x7f060056;
    private static final int C_CARDVIEW_DARK = 0x7f060055;
    private static final int C_DIVIDER = 0x7f0600ad;
    private static final int C_TAB_NOT_SELECTED = 0x7f0603aa;
    private static final int C_FAILURE = 0x7f0600c0;      // color/failureColor
    private static final int C_SUCCESS = 0x7f0603a2;      // color/successColor
    private static final int C_DEFAULT_NORMAL = 0x7f06007a;  // color/default_normal（旧 holo 蓝）
    private static final int C_DEFAULT_PRESSED = 0x7f06007b;

    private static final java.util.HashMap<Integer, Integer> ID_ROLE = new java.util.HashMap<>();
    private static final java.util.HashMap<Long, Integer> TOKEN_CACHE = new java.util.HashMap<>();

    private static volatile int cachedNight = -1;

    /** 配置变化时清掉令牌缓存，避免工具栏用旧色缓存。 */
    public static void onConfigChanged() {
        synchronized (TOKEN_CACHE) {
            TOKEN_CACHE.clear();
        }
    }

    static {
        ID_ROLE.put(C_ACCENT, ROLE_PRIMARY);
        ID_ROLE.put(C_ACCENT_COLOR, ROLE_PRIMARY);
        ID_ROLE.put(C_PRIMARY, ROLE_TOOLBAR);
        ID_ROLE.put(C_PRIMARY_DARK, ROLE_TOOLBAR);
        ID_ROLE.put(C_TEAL, ROLE_PRIMARY);
        ID_ROLE.put(C_HIGHLIGHT_TEXT_DARK, ROLE_PRIMARY);
        ID_ROLE.put(C_DEEP_TEAL_200, ROLE_PRIMARY);
        ID_ROLE.put(C_BACKGROUND, ROLE_SURFACE);
        ID_ROLE.put(C_BACKGROUND_DARK, ROLE_SURFACE);
        ID_ROLE.put(C_DRAWER_BG, ROLE_SURFACE_LOW);
        ID_ROLE.put(C_DRAWER_BG_DARK, ROLE_SURFACE_LOW);
        ID_ROLE.put(C_DARK_LINK, ROLE_PRIMARY);
        ID_ROLE.put(C_TAB_INDICATOR, ROLE_PRIMARY);
        ID_ROLE.put(C_PROGRESS_DARK, ROLE_PRIMARY_CONTAINER);
        ID_ROLE.put(C_PROGRESS_LIGHT, ROLE_SURFACE_HIGH);
        ID_ROLE.put(C_PROGRESS_ERROR, ROLE_ERROR);
        ID_ROLE.put(C_BUTTON_COLOR, ROLE_PRIMARY);
        ID_ROLE.put(C_BRAND_4162F1, ROLE_PRIMARY);
        ID_ROLE.put(C_DDD, ROLE_ON_SURFACE);
        ID_ROLE.put(C_EFEFEF, ROLE_SURFACE_LOW);
        ID_ROLE.put(C_CARDVIEW_LIGHT, ROLE_SURFACE_HIGH);
        ID_ROLE.put(C_CARDVIEW_DARK, ROLE_SURFACE_HIGH);
        ID_ROLE.put(C_DIVIDER, ROLE_OUTLINE_VARIANT);
        ID_ROLE.put(C_TAB_NOT_SELECTED, ROLE_ON_SURFACE_VARIANT);
        ID_ROLE.put(C_FAILURE, ROLE_ERROR);
        ID_ROLE.put(C_SUCCESS, ROLE_PRIMARY);
        // default_normal / default_pressed 实际是 framework 文本色（textColorPrimary 系），
        // 不是列表底色；之前误映射成 SURFACE，深色下文字变黑、看不清。
        ID_ROLE.put(C_DEFAULT_NORMAL, ROLE_ON_SURFACE);
        ID_ROLE.put(C_DEFAULT_PRESSED, ROLE_ON_SURFACE);
    }

    private Palette() {
    }

    // ---------------------------------------------------------------- 语义令牌

    public static boolean isNight() {
        try {
            Context c = RemoteConfig.AppContext.get();
            if (c != null) {
                int mode = c.getResources().getConfiguration().uiMode
                        & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
                return mode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static volatile long offCheckedAt = 0L;
    private static volatile boolean offFlag = false;

    /** 调试开关：目标进程 cache 目录里存在 theme_off 文件时，全部映射失效（用于 A/B 定位）。 */
    public static boolean off() {
        long now = android.os.SystemClock.uptimeMillis();
        if (now - offCheckedAt < 1000L) {
            return offFlag;
        }
        offCheckedAt = now;
        try {
            Context c = RemoteConfig.AppContext.get();
            offFlag = c != null && new java.io.File(c.getCacheDir(), "theme_off").exists();
        } catch (Throwable ignored) {
            offFlag = false;
        }
        return offFlag;
    }

    /** 角色 → SysColors.system_* 资源 ID（编译期内联）。 */
    public static int tokenId(int role, boolean dark) {
        switch (role) {
            case ROLE_PRIMARY:
                return dark ? SysColors.system_primary_dark : SysColors.system_primary_light;
            case ROLE_ON_PRIMARY:
                return dark ? SysColors.system_on_primary_dark : SysColors.system_on_primary_light;
            case ROLE_PRIMARY_CONTAINER:
                return dark ? SysColors.system_primary_container_dark : SysColors.system_primary_container_light;
            case ROLE_ON_PRIMARY_CONTAINER:
                return dark ? SysColors.system_on_primary_container_dark : SysColors.system_on_primary_container_light;
            case ROLE_SECONDARY:
                return dark ? SysColors.system_secondary_dark : SysColors.system_secondary_light;
            case ROLE_TERTIARY:
                return dark ? SysColors.system_tertiary_dark : SysColors.system_tertiary_light;
            case ROLE_SURFACE:
                return dark ? SysColors.system_surface_dark : SysColors.system_surface_light;
            case ROLE_SURFACE_LOW:
                return dark ? SysColors.system_surface_container_low_dark : SysColors.system_surface_container_low_light;
            case ROLE_SURFACE_HIGH:
                return dark ? SysColors.system_surface_container_high_dark : SysColors.system_surface_container_high_light;
            case ROLE_ON_SURFACE:
                return dark ? SysColors.system_on_surface_dark : SysColors.system_on_surface_light;
            case ROLE_ON_SURFACE_VARIANT:
                return dark ? SysColors.system_on_surface_variant_dark : SysColors.system_on_surface_variant_light;
            case ROLE_OUTLINE_VARIANT:
                return dark ? SysColors.system_outline_variant_dark : SysColors.system_outline_variant_light;
            case ROLE_ERROR:
                return dark ? SysColors.system_error_dark : SysColors.system_error_light;
            case ROLE_TOOLBAR:
            default:
                return dark ? SysColors.system_primary_dark : SysColors.system_primary_light;
        }
    }

    /** 解析系统令牌为实际 ARGB；走系统 Resources，避免被自身 hook 递归。 */
    public static int tokenColor(int role) {
        boolean dark = isNight();
        if ((dark ? 1 : 0) != cachedNight) {
            synchronized (TOKEN_CACHE) {
                TOKEN_CACHE.clear();
            }
            cachedNight = dark ? 1 : 0;
        }
        long key = ((long) role << 1) | (dark ? 1 : 0);
        Integer hit;
        synchronized (TOKEN_CACHE) {
            hit = TOKEN_CACHE.get(key);
        }
        if (hit != null) {
            return hit;
        }
        int color;
        try {
            int id = tokenId(role, dark);
            color = android.content.res.Resources.getSystem().getColor(id, null);
        } catch (Throwable t) {
            // API < 34 没有 system_primary_light 这批语义令牌，逐级回落
            color = fallbackColor(role, dark);
        }
        synchronized (TOKEN_CACHE) {
            TOKEN_CACHE.put(key, color);
        }
        return color;
    }

    // ---------------------------------------------------------------- 低版本兜底

    /**
     * 语义令牌不可用时的回落链：
     *  - API 31/32/33：只有 system_accent1_* / system_neutral1|2_* 这些 tonal 令牌，用它们合成角色
     *  - API 29/30：连 tonal 令牌都没有，退回 Material 基线配色
     */
    private static int fallbackColor(int role, boolean dark) {
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            try {
                return tonal(role, dark);
            } catch (Throwable ignored) {
            }
        }
        return baseline(role, dark);
    }

    private static int tonal(int role, boolean dark) {
        android.content.res.Resources r = android.content.res.Resources.getSystem();
        int id;
        switch (role) {
            case ROLE_ON_PRIMARY:
                id = dark ? SysColors.system_accent1_1000 : SysColors.system_accent1_0;
                break;
            case ROLE_PRIMARY_CONTAINER:
                id = dark ? SysColors.system_accent1_700 : SysColors.system_accent1_100;
                break;
            case ROLE_ON_PRIMARY_CONTAINER:
                id = dark ? SysColors.system_accent1_100 : SysColors.system_accent1_900;
                break;
            case ROLE_SECONDARY:
                id = dark ? SysColors.system_accent1_300 : SysColors.system_accent1_500;
                break;
            case ROLE_TERTIARY:
                id = dark ? SysColors.system_accent1_400 : SysColors.system_accent1_700;
                break;
            case ROLE_SURFACE:
                id = dark ? SysColors.system_neutral1_10 : SysColors.system_neutral1_50;
                break;
            case ROLE_SURFACE_LOW:
                id = dark ? SysColors.system_neutral1_10 : SysColors.system_neutral1_100;
                break;
            case ROLE_SURFACE_HIGH:
                id = dark ? SysColors.system_neutral1_100 : SysColors.system_neutral1_0;
                break;
            case ROLE_ON_SURFACE:
                id = dark ? SysColors.system_neutral1_900 : SysColors.system_neutral1_10;
                break;
            case ROLE_ON_SURFACE_VARIANT:
                id = dark ? SysColors.system_neutral2_200 : SysColors.system_neutral2_600;
                break;
            case ROLE_OUTLINE_VARIANT:
                id = dark ? SysColors.system_neutral2_400 : SysColors.system_neutral2_700;
                break;
            case ROLE_PRIMARY:
            case ROLE_TOOLBAR:
            default:
                id = dark ? SysColors.system_accent1_200 : SysColors.system_accent1_600;
                break;
        }
        return r.getColor(id, null);
    }

    /** Material 基线配色（API 29/30 用）。 */
    private static int baseline(int role, boolean dark) {
        switch (role) {
            case ROLE_ON_PRIMARY:
                return 0xFFFFFFFF;
            case ROLE_PRIMARY_CONTAINER:
                return dark ? 0xFF4F378B : 0xFFEADDFF;
            case ROLE_ON_PRIMARY_CONTAINER:
                return dark ? 0xFFEADDFF : 0xFF21005D;
            case ROLE_SECONDARY:
                return dark ? 0xFFCCC2DC : 0xFF625B71;
            case ROLE_TERTIARY:
                return dark ? 0xFFEFB8C8 : 0xFF7D5260;
            case ROLE_SURFACE:
                return dark ? 0xFF141218 : 0xFFFEF7FF;
            case ROLE_SURFACE_LOW:
                return dark ? 0xFF1D1B20 : 0xFFF7F2FA;
            case ROLE_SURFACE_HIGH:
                return dark ? 0xFF211F26 : 0xFFECE6F0;
            case ROLE_ON_SURFACE:
                return dark ? 0xFFE6E0E9 : 0xFF1D1B20;
            case ROLE_ON_SURFACE_VARIANT:
                return dark ? 0xFFCAC4D0 : 0xFF49454F;
            case ROLE_OUTLINE_VARIANT:
                return dark ? 0xFF49454F : 0xFFCAC4D0;
            case ROLE_ERROR:
                return dark ? 0xFFFFB4AB : 0xFFB3261E;
            case ROLE_PRIMARY:
            case ROLE_TOOLBAR:
            default:
                return dark ? 0xFFD0BCFF : 0xFF6750A4;
        }
    }

    /** AMOLED：深色模式下把 surface 家族压到纯黑/近黑，省电且更「黑」。 */
    private static int applyAmoled(int role, int color) {
        switch (role) {
            case ROLE_SURFACE:
                return 0xFF000000;
            case ROLE_SURFACE_LOW:
                return 0xFF000000;
            case ROLE_SURFACE_HIGH:
                return 0xFF101010;
            default:
                return color;
        }
    }

    // ---------------------------------------------------------------- 角色解析


    /** 角色最终颜色：自定义取色优先，否则语义令牌，必要时做亮度补偿。 */
    public static int roleColor(int role) {
        boolean follow = RemoteConfig.isFollowWallpaper();
        int custom = RemoteConfig.getCustomColor();
        if (!follow && custom != 0) {
            if (role == ROLE_TOOLBAR) {
                return ensureWhiteText(custom);
            }
            if (role == ROLE_PRIMARY || role == ROLE_SECONDARY || role == ROLE_TERTIARY) {
                return custom;
            }
            if (role == ROLE_ON_PRIMARY) {
                return luminance(custom) > 0.55 ? Color.BLACK : Color.WHITE;
            }
        }
        int color = tokenColor(role);
        if (isNight() && RemoteConfig.isAmoled()) {
            color = applyAmoled(role, color);
        }
        return color;
    }

    /** 圆角半径（dp）与超椭圆指数 2/n。 */
    public static float radiusPx() {
        return dp(RemoteConfig.getRadiusDp());
    }

    public static float exponentHalf() {
        float n = RemoteConfig.getExponentN();
        if (n < 2.2f) {
            n = 2.2f;
        }
        if (n > 8f) {
            n = 8f;
        }
        return 2f / n;
    }

    /** 工具栏压暗到白字对比度 >= 4.5。 */
    public static int ensureWhiteText(int color) {
        int alpha = color & 0xFF000000;
        int c = color;
        int guard = 0;
        while (contrastWithWhite(c) < 4.5f && guard++ < 24) {
            float[] hsv = new float[3];
            Color.colorToHSV(c, hsv);
            hsv[2] = Math.max(0f, hsv[2] - 0.06f);
            c = Color.HSVToColor(hsv) | alpha;
        }
        return c;
    }

    public static float contrastWithWhite(int color) {
        float l = luminance(color);
        return 1.05f / (l + 0.05f);
    }

    public static float luminance(int color) {
        float r = Color.red(color) / 255f;
        float g = Color.green(color) / 255f;
        float b = Color.blue(color) / 255f;
        r = r <= 0.03928f ? r / 12.92f : (float) Math.pow((r + 0.055f) / 1.055f, 2.4);
        g = g <= 0.03928f ? g / 12.92f : (float) Math.pow((g + 0.055f) / 1.055f, 2.4);
        b = b <= 0.03928f ? b / 12.92f : (float) Math.pow((b + 0.055f) / 1.055f, 2.4);
        return 0.2126f * r + 0.7152f * g + 0.0722f * b;
    }

    // ---------------------------------------------------------------- 映射

    /** 资源 ID → 角色；未知返回 0。 */
    /**
     * 资源 ID → 角色。
     * 顺序是「名字优先」：1DM+ 升级后 ID 可能整体漂移，而资源名是稳定的；
     * 只有名字匹配不到规则时，才回落到编译期 ID 表（覆盖 abc_/mtrl_ 这类无名资源）。
     * 名字查询带缓存，每个 ID 只查一次。
     */
    public static int roleOfId(int resId) {
        int byName = roleOfName(resId);
        if (byName != 0) {
            Integer hard = ID_ROLE.get(resId);
            if (hard != null && hard != byName) {
                // 名字说是 A 角色，ID 表说是 B 角色 —— 说明目标应用升级后 ID 漂移了，以名字为准
                driftWarned.add(resId);
                IdmThemeModule.log(4, "resource drift on 0x" + Integer.toHexString(resId)
                        + " name-role=" + byName + " id-role=" + hard + " -> use name");
            }
            return byName;
        }
        Integer r = ID_ROLE.get(resId);
        return r != null ? r : 0;
    }

    private static final java.util.HashSet<Integer> driftWarned = new java.util.HashSet<>();

    private static final java.util.HashMap<Integer, Integer> NAME_CACHE = new java.util.HashMap<>();

    /** 按资源名兜底，覆盖同一套配色在其它主题/变体里的拷贝。 */
    private static int roleOfName(int resId) {
        if ((resId >>> 24) != 0x7f) {
            return 0;
        }
        synchronized (NAME_CACHE) {
            Integer c = NAME_CACHE.get(resId);
            if (c != null) {
                return c;
            }
        }
        int role = 0;
        try {
            Context ctx = RemoteConfig.AppContext.get();
            if (ctx != null) {
                String name = ctx.getResources().getResourceEntryName(resId);
                role = roleOfNameString(name);
            }
        } catch (Throwable ignored) {
        }
        synchronized (NAME_CACHE) {
            NAME_CACHE.put(resId, role);
        }
        return role;
    }

    static int roleOfNameString(String n) {
        if (n == null) {
            return 0;
        }
        String s = n.toLowerCase(java.util.Locale.ROOT);
        // 一定不能动的中性色
        if (s.equals("white") || s.equals("black") || s.equals("transparent")
                || s.startsWith("bpwhite") || s.startsWith("bpblack") || s.startsWith("bp_transparent")
                || s.equals("cccccc") || s.equals("cfcfcf") || s.equals("ddd") || s.equals("efefef")) {
            return 0;
        }
        // 选中态的半透明叠加层保持原样
        if (s.startsWith("selected_light") || s.startsWith("selected_dark")) {
            return 0;
        }
        if (s.contains("highlighted_text") || s.contains("text_highlight") || s.contains("highlighttext")) {
            return ROLE_PRIMARY;
        }
        if (s.contains("link")) {
            return ROLE_PRIMARY;
        }
        if (s.contains("tabindicator") || s.contains("tab_indicator")
                || s.contains("tabnotselected") || s.contains("tab_not_selected")) {
            // 未选中文字用 on_surface_variant；深色模式下 on_primary 是深色，会看不见
            return ROLE_ON_SURFACE_VARIANT;
        }
        if (s.contains("progressview") || s.contains("progress_color")) {
            if (s.contains("error")) return ROLE_ERROR;
            if (s.contains("dark")) return ROLE_PRIMARY_CONTAINER;
            if (s.contains("light")) return ROLE_SURFACE_HIGH;
            return ROLE_PRIMARY;
        }
        if (s.contains("buttoncolor") || s.contains("button_color")) {
            return ROLE_PRIMARY;
        }
        if (s.contains("teal") || s.equals("accent") || s.endsWith("_accent")
                || s.contains("accent_color") || s.contains("cbrb")) {
            return ROLE_PRIMARY;
        }
        if (s.contains("42f1") || s.contains("80cbc4")) {
            return ROLE_PRIMARY;
        }
        if (s.equals("primary") || s.equals("primary_dark") || s.equals("primary_light")) {
            return ROLE_TOOLBAR;
        }
        // framework 文本色（default_normal / default_pressed）按正文色映射
        if (s.equals("default_normal") || s.equals("default_pressed")) {
            return ROLE_ON_SURFACE;
        }
        if (s.contains("drawer_background")) {
            return ROLE_SURFACE_LOW;
        }
        if (s.contains("card_background") || s.contains("card_bg")) {
            return ROLE_SURFACE_HIGH;
        }
        if (s.equals("background") || s.equals("background_dark") || s.equals("window_background")) {
            return ROLE_SURFACE;
        }
        if (s.contains("divider")) {
            return ROLE_OUTLINE_VARIANT;
        }
        if (s.contains("secondary_text")) {
            return ROLE_ON_SURFACE_VARIANT;
        }
        return 0;
    }

    // ---------------------------------------------------------------- 调试

    private static final java.util.HashSet<Long> LOGGED = new java.util.HashSet<>();

    /** 记录一次未命中的取色，便于用 logcat 补映射表；每个组合只记一次，上限 300 条。 */
    public static void debugUnmapped(String kind, int resId, int color) {
        long key = ((long) resId << 32) | (color & 0xFFFFFFFFL);
        synchronized (LOGGED) {
            if (LOGGED.size() >= 300 || !LOGGED.add(key)) {
                return;
            }
        }
        String name = "?";
        try {
            Context c = RemoteConfig.AppContext.get();
            if (c != null && (resId >>> 24) == 0x7f) {
                name = c.getResources().getResourceEntryName(resId);
            }
        } catch (Throwable ignored) {
        }
        IdmThemeModule.log(2, "MISS " + kind + " id=0x" + Integer.toHexString(resId)
                + " name=" + name + " value=#" + String.format("%08x", color));
    }

    /** 映射后的实际颜色；不需要映射返回 0。保留原 alpha。 */
    public static int mapColorValue(int resId, int original) {
        if (off()) {
            return 0;
        }
        int role = roleOfId(resId);
        if (role == 0) {
            if (original != -1) {
                debugUnmapped("getColor", resId, original);
            }
            return 0;
        }
        int mapped = roleColor(role);
        int alpha = original >>> 24;
        if (alpha != 0xFF) {
            mapped = (mapped & 0x00FFFFFF) | (alpha << 24);
        }
        return mapped;
    }

    /**
     * 资源 ID → 系统令牌资源 ID（供 resolveAttribute 返回引用用）。
     * 不用原始颜色，保证下游 getColor/getColorStateList 还能正常解析。
     */
    public static int mapIdToTokenId(int resId) {
        if (off()) {
            return 0;
        }
        int role = roleOfId(resId);
        if (role == 0) {
            return 0;
        }
        if (!RemoteConfig.isFollowWallpaper() && RemoteConfig.getCustomColor() != 0) {
            return 0; // 自定义颜色无法用引用表达，走值路径
        }
        return tokenId(role, isNight());
    }

    /** 弹窗卡片底色：system_surface_container_high。 */
    public static int cardColor() {
        return roleColor(ROLE_SURFACE_HIGH);
    }

    // ---------------------------------------------------------------- 值匹配兜底

    /** 原版品牌色 → 角色。inflate 走 TypedArray 时资源 ID 已丢失，只能按值匹配。 */
    private static final java.util.HashMap<Integer, Integer> VALUE_ROLE = new java.util.HashMap<>();

    static {
        VALUE_ROLE.put(0x80CBC4, ROLE_PRIMARY);   // 原版青绿主色
        VALUE_ROLE.put(0x4DB6AC, ROLE_PRIMARY);
        VALUE_ROLE.put(0x26A69A, ROLE_PRIMARY);
        VALUE_ROLE.put(0x009688, ROLE_PRIMARY);
        VALUE_ROLE.put(0x7E57C2, ROLE_PRIMARY);   // 浅色主题 accent
        VALUE_ROLE.put(0x5E35B1, ROLE_TOOLBAR);   // 浅色主题 primary
        VALUE_ROLE.put(0x46BDDD, ROLE_PRIMARY);   // darkLink
        VALUE_ROLE.put(0xFFD54F, ROLE_PRIMARY);   // tabIndicator
        VALUE_ROLE.put(0x689F99, ROLE_PRIMARY_CONTAINER); // progressview_dark：深色行底色用暗容器色
        VALUE_ROLE.put(0x0073EF, ROLE_PRIMARY);   // accent_color
        VALUE_ROLE.put(0x4162F1, ROLE_PRIMARY);   // color_4162f1
        VALUE_ROLE.put(0x7986CB, ROLE_PRIMARY);   // buttonColor
    }

    /** 按颜色值映射；不是品牌色返回 0。保留原 alpha。 */
    public static int mapByValue(int color) {
        if (color == 0 || off()) {
            return 0;
        }
        Integer role = VALUE_ROLE.get(color & 0x00FFFFFF);
        if (role == null) {
            return 0;
        }
        int mapped = roleColor(role);
        int alpha = color >>> 24;
        if (alpha != 0xFF) {
            mapped = (mapped & 0x00FFFFFF) | (alpha << 24);
        }
        return mapped;
    }

    // ---------------------------------------------------------------- 背景/Drawable

    /** 中性底面值 → 角色。仅在描边/背景 drawable 上启用，避免误伤文字色。 */
    private static final java.util.HashMap<Integer, Integer> NEUTRAL_ROLE = new java.util.HashMap<>();

    static {
        NEUTRAL_ROLE.put(0xFFFFFF, ROLE_SURFACE);
        NEUTRAL_ROLE.put(0xFAFAFA, ROLE_SURFACE);
        NEUTRAL_ROLE.put(0xF5F5F5, ROLE_SURFACE_LOW);
        NEUTRAL_ROLE.put(0xEFEFEF, ROLE_SURFACE_LOW);
        NEUTRAL_ROLE.put(0xEEEEEE, ROLE_SURFACE_LOW);
        NEUTRAL_ROLE.put(0xE7E7E7, ROLE_SURFACE_LOW);
        NEUTRAL_ROLE.put(0xE5E5E5, ROLE_SURFACE_LOW);
        NEUTRAL_ROLE.put(0xDDDDDD, ROLE_SURFACE_LOW);
        NEUTRAL_ROLE.put(0xCCCCCC, ROLE_OUTLINE_VARIANT);
        NEUTRAL_ROLE.put(0xCFCFCF, ROLE_OUTLINE_VARIANT);
        NEUTRAL_ROLE.put(0x303030, ROLE_SURFACE);
        NEUTRAL_ROLE.put(0x2B2B2B, ROLE_SURFACE);
        NEUTRAL_ROLE.put(0x424242, ROLE_SURFACE_LOW);
    }

    /**
     * 背景用途的映射：同一个品牌色当「大面积底色」用时，深色模式下不能变成浅色主色，
     * 否则列表行会变成一片浅色、和深色主题的文字冲突。这里压回 surface_container_low。
     */
    public static int mapForBackground(int color) {
        if (color == 0) {
            return 0;
        }
        int rgb = color & 0x00FFFFFF;
        Integer role = VALUE_ROLE.get(rgb);
        int mapped = mapDrawableColor(0, color);
        if (isNight()) {
            // 品牌色本身，或者「已经被映射成强调色」的颜色，当背景用时都压回 surface。
            // 后者是 1DM 主题表在初始化时把我们给出的强调色存了下来，后面直接拿来刷行底色。
            boolean isAccent = role != null
                    && (role == ROLE_PRIMARY || role == ROLE_TOOLBAR || role == ROLE_PRIMARY_CONTAINER);
            if (!isAccent) {
                int accent = roleColor(ROLE_PRIMARY) & 0x00FFFFFF;
                int accentToolbar = roleColor(ROLE_TOOLBAR) & 0x00FFFFFF;
                int accentToken = tokenColor(ROLE_PRIMARY) & 0x00FFFFFF;
                int accentToolbarToken = tokenColor(ROLE_TOOLBAR) & 0x00FFFFFF;
                isAccent = rgb == accent || rgb == accentToolbar
                        || rgb == accentToken || rgb == accentToolbarToken;
            }
            if (isAccent) {
                int surface = roleColor(ROLE_SURFACE_LOW);
                int alpha = color >>> 24;
                return (surface & 0x00FFFFFF) | (alpha << 24);
            }
        }
        return mapped;
    }

    /**
     * 自绘控件（ProgressView 用 Canvas.drawRect 画整行底色）走的是 Paint#setColor，
     * 没有「背景 / 前景」的上下文可判断。这里在深色模式下把强调色往 surface 里压，
     * 行底色接近纯黑但仍带一点主题味，进度条也还看得见。
     */
    private static int toneDownForPaint(int color) {
        int surface = roleColor(ROLE_SURFACE_LOW) & 0x00FFFFFF;
        int accent = color & 0x00FFFFFF;
        int p1 = roleColor(ROLE_PRIMARY) & 0x00FFFFFF;
        int p2 = roleColor(ROLE_TOOLBAR) & 0x00FFFFFF;
        int p3 = tokenColor(ROLE_PRIMARY) & 0x00FFFFFF;
        int p4 = tokenColor(ROLE_TOOLBAR) & 0x00FFFFFF;
        if (accent == p1 || accent == p2 || accent == p3 || accent == p4) {
            int r = (int) (((surface >> 16 & 0xFF) * 0.86f) + ((accent >> 16 & 0xFF) * 0.14f));
            int g = (int) (((surface >> 8 & 0xFF) * 0.86f) + ((accent >> 8 & 0xFF) * 0.14f));
            int b = (int) (((surface & 0xFF) * 0.86f) + ((accent & 0xFF) * 0.14f));
            int alpha = color >>> 24;
            return (alpha << 24) | (r << 16) | (g << 8) | b;
        }
        return 0;
    }

    /** 自绘背景专用的少量中性色（Popup/ProgressView 里硬编码的那几个灰）。 */
    private static final java.util.HashMap<Integer, Integer> PAINT_NEUTRAL = new java.util.HashMap<>();

    static {
        PAINT_NEUTRAL.put(0xDDDDDD, ROLE_SURFACE);
        PAINT_NEUTRAL.put(0xDCDCDC, ROLE_SURFACE);
        PAINT_NEUTRAL.put(0xDADADA, ROLE_SURFACE);
        PAINT_NEUTRAL.put(0xDEDEDE, ROLE_SURFACE);
        PAINT_NEUTRAL.put(0xE0E0E0, ROLE_SURFACE);
        PAINT_NEUTRAL.put(0xEFEFEF, ROLE_SURFACE_LOW);
    }

    /** Paint 上色：只认精确的品牌色与少数中性灰，其余一律不动。 */
    public static int mapPaintColor(int color) {
        if (color == 0 || off()) {
            return 0;
        }
        int rgb = color & 0x00FFFFFF;
        Integer role = VALUE_ROLE.get(rgb);
        if (role == null) {
            role = PAINT_NEUTRAL.get(rgb);
        }
        if (role == null) {
            if (isNight()) {
                int toned = toneDownForPaint(color);
                if (toned != 0) {
                    return toned;
                }
            }
            return 0;
        }
        int mapped = roleColor(role);
        int alpha = color >>> 24;
        if (alpha != 0xFF) {
            mapped = (mapped & 0x00FFFFFF) | (alpha << 24);
        }
        return mapped == color ? 0 : mapped;
    }

    /** Drawable 上色：先按资源 ID，再按 drawable 名，最后按品牌色/中性色值。 */
    public static int mapDrawableColor(int resId, int color) {
        if (color == 0 || off()) {
            return 0;
        }
        int role = 0;
        if (resId != 0) {
            role = roleOfId(resId);
        }
        if (role == 0) {
            Integer v = VALUE_ROLE.get(color & 0x00FFFFFF);
            if (v != null) {
                role = v;
            }
        }
        if (role == 0) {
            Integer v = NEUTRAL_ROLE.get(color & 0x00FFFFFF);
            if (v != null) {
                role = v;
            }
        }
        if (role == 0) {
            debugUnmapped("drawable", resId, color);
            return 0;
        }
        int mapped = roleColor(role);
        int alpha = color >>> 24;
        if (alpha != 0xFF) {
            mapped = (mapped & 0x00FFFFFF) | (alpha << 24);
        }
        return mapped == color ? 0 : mapped;
    }



    public static int dp(float v) {
        try {
            Context c = RemoteConfig.AppContext.get();
            if (c != null) {
                return Math.round(v * c.getResources().getDisplayMetrics().density);
            }
        } catch (Throwable ignored) {
        }
        return Math.round(v * 3f);
    }
}
