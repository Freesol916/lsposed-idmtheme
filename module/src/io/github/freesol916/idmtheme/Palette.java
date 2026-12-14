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
        ID_ROLE.put(C_PROGRESS_DARK, ROLE_PRIMARY);
        ID_ROLE.put(C_PROGRESS_LIGHT, ROLE_SURFACE_HIGH);
        ID_ROLE.put(C_PROGRESS_ERROR, ROLE_ERROR);
        ID_ROLE.put(C_BUTTON_COLOR, ROLE_PRIMARY);
        ID_ROLE.put(C_BRAND_4162F1, ROLE_PRIMARY);
        ID_ROLE.put(C_DDD, ROLE_SURFACE_LOW);
        ID_ROLE.put(C_EFEFEF, ROLE_SURFACE_LOW);
        ID_ROLE.put(C_CARDVIEW_LIGHT, ROLE_SURFACE_HIGH);
        ID_ROLE.put(C_CARDVIEW_DARK, ROLE_SURFACE_HIGH);
        ID_ROLE.put(C_DIVIDER, ROLE_OUTLINE_VARIANT);
        ID_ROLE.put(C_TAB_NOT_SELECTED, ROLE_ON_PRIMARY);
        ID_ROLE.put(C_FAILURE, ROLE_ERROR);
        ID_ROLE.put(C_SUCCESS, ROLE_PRIMARY);
        ID_ROLE.put(C_DEFAULT_NORMAL, ROLE_PRIMARY);
        ID_ROLE.put(C_DEFAULT_PRESSED, ROLE_PRIMARY);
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
            color = 0xFF6750A4; // 兜底，不应发生
        }
        synchronized (TOKEN_CACHE) {
            TOKEN_CACHE.put(key, color);
        }
        return color;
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
        return tokenColor(role);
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
    public static int roleOfId(int resId) {
        Integer r = ID_ROLE.get(resId);
        if (r != null) {
            return r;
        }
        return roleOfName(resId);
    }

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
            // Tab 条底色是主色，指示条和未选中文字都要用 on_primary
            return ROLE_ON_PRIMARY;
        }
        if (s.contains("progressview") || s.contains("progress_color")) {
            return s.contains("error") ? ROLE_ERROR : ROLE_PRIMARY;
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

    /** 记录一次未命中的取色，便于用 logcat 补映射表；每个 ID 只记一次，上限 300 条。 */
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
        IdmThemeModule.log(3, "MISS " + kind + " id=0x" + Integer.toHexString(resId)
                + " name=" + name + " value=#" + String.format("%08x", color));
    }

    /** 映射后的实际颜色；不需要映射返回 0。保留原 alpha。 */
    public static int mapColorValue(int resId, int original) {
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
        VALUE_ROLE.put(0x689F99, ROLE_PRIMARY);   // progressview_dark
        VALUE_ROLE.put(0x0073EF, ROLE_PRIMARY);   // accent_color
        VALUE_ROLE.put(0x4162F1, ROLE_PRIMARY);   // color_4162f1
        VALUE_ROLE.put(0x7986CB, ROLE_PRIMARY);   // buttonColor
    }

    /** 按颜色值映射；不是品牌色返回 0。保留原 alpha。 */
    public static int mapByValue(int color) {
        if (color == 0) {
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
        if (color == 0) {
            return 0;
        }
        int rgb = color & 0x00FFFFFF;
        Integer role = VALUE_ROLE.get(rgb);
        if (role == null) {
            role = PAINT_NEUTRAL.get(rgb);
        }
        if (role == null) {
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
        if (color == 0) {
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



    /** 圆角半径（dp）与 2/n 指数，来自模块配置。 */
    public static float radiusPx() {
        return dp(RemoteConfig.getRadiusDp());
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
