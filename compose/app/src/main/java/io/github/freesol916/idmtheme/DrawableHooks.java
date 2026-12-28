package io.github.freesol916.idmtheme;

import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.Log;

import java.lang.reflect.Field;
import java.util.List;

/**
 * 视图背景是最大的一块漏网区域。
 *
 * 布局里写 android:background="@color/primary" 或 @drawable/xxx 时，走的是
 * Resources#loadDrawable(TypedValue, id, Theme) → ColorDrawable/GradientDrawable，
 * 完全不经过 Resources#getColor / TypedArray#getColor。
 * 所以工具栏、Tab 条、列表底色、FAB 这些「看起来没被改」的地方都在这条路径上。
 *
 * 这里拿到资源 ID 后重上色，递归处理 Layer/State/Ripple/Inset/Clip。
 */
public final class DrawableHooks {

    private static final String TAG = "IdmTheme";

    private DrawableHooks() {
    }

    /** 取 drawable 的实色，取不到返回 0。 */
    public static int colorOf(Drawable d) {
        try {
            if (d instanceof ColorDrawable) {
                return ((ColorDrawable) d).getColor();
            }
            if (d instanceof GradientDrawable) {
                ColorStateList cs = ((GradientDrawable) d).getColor();
                return cs != null ? cs.getDefaultColor() : 0;
            }
            if (d.getClass().getName().endsWith("MaterialShapeDrawable")) {
                Object cs = d.getClass().getMethod("getFillColor").invoke(d);
                return cs instanceof ColorStateList ? ((ColorStateList) cs).getDefaultColor() : 0;
            }
            if (d instanceof android.graphics.drawable.ShapeDrawable) {
                return ((android.graphics.drawable.ShapeDrawable) d).getPaint().getColor();
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    public static void recolor(Drawable d, int resId, int depth) {
        recolor(d, resId, depth, false);
    }

    /**
     * @param asBackground true 表示这块 drawable 是当背景铺开的（列表行、Tab 条、卡片），
     *                     背景用途在深色下要走 surface 而不是强调色。
     */
    public static void recolor(Drawable d, int resId, int depth, boolean asBackground) {
        if (d == null || depth > 6) {
            return;
        }
        try {
            if (d instanceof ColorDrawable) {
                ColorDrawable cd = (ColorDrawable) d;
                int m = asBackground ? Palette.mapForBackground(cd.getColor())
                        : Palette.mapDrawableColor(resId, cd.getColor());
                if (m != 0) {
                    cd.setColor(m);
                }
                return;
            }
            if (d instanceof GradientDrawable) {
                GradientDrawable gd = (GradientDrawable) d;
                ColorStateList cs = gd.getColor();
                int cur = cs != null ? cs.getDefaultColor() : 0;
                int m = asBackground ? Palette.mapForBackground(cur)
                        : Palette.mapDrawableColor(resId, cur);
                if (m != 0 && m != cur) {
                    gd.setColor(m);
                }
                return;
            }
            if (d.getClass().getName().endsWith("MaterialShapeDrawable")) {
                try {
                    Object cs = d.getClass().getMethod("getFillColor").invoke(d);
                    int cur = cs instanceof ColorStateList ? ((ColorStateList) cs).getDefaultColor() : 0;
                    int m = Palette.mapDrawableColor(resId, cur);
                    if (m != 0) {
                        d.getClass().getMethod("setFillColor", ColorStateList.class)
                                .invoke(d, ColorStateList.valueOf(m));
                    }
                } catch (Throwable ignored) {
                }
                return;
            }
            if (d instanceof android.graphics.drawable.ShapeDrawable) {
                android.graphics.drawable.ShapeDrawable sd = (android.graphics.drawable.ShapeDrawable) d;
                int cur = sd.getPaint().getColor();
                // 纯白 ShapeDrawable 多是加号/图标（FAB 前景），不能被 NEUTRAL_ROLE 白色→surface 映射成黑色
                if (cur == 0xFFFFFFFF) {
                    return;
                }
                int m = Palette.mapDrawableColor(resId, cur);
                if (m != 0) {
                    sd.getPaint().setColor(m);
                }
                return;
            }
            if (d instanceof LayerDrawable) {
                LayerDrawable ld = (LayerDrawable) d;
                for (int i = 0; i < ld.getNumberOfLayers(); i++) {
                    recolor(ld.getDrawable(i), 0, depth + 1, asBackground);
                }
                return;
            }
            if (d instanceof RippleDrawable) {
                RippleDrawable rd = (RippleDrawable) d;
                int n = rd.getNumberOfLayers();
                for (int i = 0; i < n; i++) {
                    recolor(rd.getDrawable(i), 0, depth + 1, asBackground);
                }
                return;
            }
            if (d instanceof StateListDrawable) {
                try {
                    Field f = StateListDrawable.class.getDeclaredField("mStateList");
                    f.setAccessible(true);
                    Object list = f.get(d);
                    if (list instanceof List) {
                        for (Object o : (List<?>) list) {
                            if (o instanceof android.util.Pair) {
                                recolor((Drawable) ((android.util.Pair<?, ?>) o).second, 0, depth + 1, asBackground);
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
                return;
            }
            if (d instanceof InsetDrawable) {
                recolor(((InsetDrawable) d).getDrawable(), 0, depth + 1, asBackground);
                return;
            }
            if (d instanceof android.graphics.drawable.ClipDrawable) {
                recolor(((android.graphics.drawable.ClipDrawable) d).getDrawable(), 0, depth + 1, asBackground);
            }
        } catch (Throwable t) {
            Log.w(TAG, "recolor failed", t);
        }
    }
}
