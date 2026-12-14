package io.github.freesol916.idmtheme;

import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Window;

import io.github.libxposed.api.XposedModule;

/**
 * 配色 hook：覆盖应用读颜色的所有主要路径。
 *
 * 注意：Resources#loadDrawable(TypedValue,int,Theme) 是隐藏 API，Android 14+ 上
 * getMethod 直接抛 NoSuchMethodException。所以背景改走公开的
 * TypedArray#getDrawable / Resources#getDrawable，并用 TypedArray#getResourceId
 * 反查属性对应的资源 ID。
 *
 * 每个 hook 单独 try/catch：一条装不上不能拖垮后面所有 hook。
 */
public final class ThemeHooks {

    private ThemeHooks() {
    }

    public static void install(final XposedModule module, ClassLoader cl) {
        // ---- Resources 取色 ----
        safe("getColor(int)", () -> module.hook(Resources.class.getMethod("getColor", int.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            Resources r = (Resources) chain.getThisObject();
            if (r == Resources.getSystem()) {
                return chain.proceed();
            }
            int id = (Integer) chain.getArg(0);
            int mapped = Palette.mapColorValue(id, -1);
            if (mapped != 0) {
                return mapped;
            }
            Object origin = chain.proceed();
            int byValue = Palette.mapByValue((Integer) origin);
            if (byValue == 0) {
                Palette.debugUnmapped("getColor", id, (Integer) origin);
            }
            return byValue != 0 ? byValue : origin;
        }));

        safe("getColor(int,Theme)", () -> module.hook(Resources.class.getMethod("getColor", int.class, Resources.Theme.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            Resources r = (Resources) chain.getThisObject();
            if (r == Resources.getSystem()) {
                return chain.proceed();
            }
            int id = (Integer) chain.getArg(0);
            int mapped = Palette.mapColorValue(id, -1);
            if (mapped != 0) {
                return mapped;
            }
            Object origin = chain.proceed();
            int byValue = Palette.mapByValue((Integer) origin);
            if (byValue == 0) {
                Palette.debugUnmapped("getColor", id, (Integer) origin);
            }
            return byValue != 0 ? byValue : origin;
        }));

        // ---- Resources 颜色列表 ----
        safe("getColorStateList(int)", () -> module.hook(Resources.class.getMethod("getColorStateList", int.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            Resources r = (Resources) chain.getThisObject();
            if (r == Resources.getSystem()) {
                return chain.proceed();
            }
            int id = (Integer) chain.getArg(0);
            int mapped = Palette.mapColorValue(id, -1);
            if (mapped == 0) {
                return chain.proceed();
            }
            return mapCsl((ColorStateList) chain.proceed(), mapped);
        }));

        safe("getColorStateList(int,Theme)", () -> module.hook(Resources.class.getMethod("getColorStateList", int.class, Resources.Theme.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            Resources r = (Resources) chain.getThisObject();
            if (r == Resources.getSystem()) {
                return chain.proceed();
            }
            int id = (Integer) chain.getArg(0);
            int mapped = Palette.mapColorValue(id, -1);
            if (mapped == 0) {
                return chain.proceed();
            }
            return mapCsl((ColorStateList) chain.proceed(), mapped);
        }));

        // ---- TypedArray 取色（inflate 主路径）----
        safe("ta.getColor", () -> module.hook(TypedArray.class.getMethod("getColor", int.class, int.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            Object origin = chain.proceed();
            int byValue = Palette.mapByValue((Integer) origin);
            return byValue != 0 ? byValue : origin;
        }));

        safe("ta.getColorStateList", () -> module.hook(TypedArray.class.getMethod("getColorStateList", int.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            ColorStateList csl = (ColorStateList) chain.proceed();
            int byValue = Palette.mapByValue(csl.getDefaultColor());
            return byValue == 0 ? csl : mapCsl(csl, byValue);
        }));

        // ---- TypedArray 取 Drawable：布局 android:background 的正路 ----
        safe("ta.getDrawable", () -> module.hook(TypedArray.class.getMethod("getDrawable", int.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            TypedArray ta = (TypedArray) chain.getThisObject();
            int idx = (Integer) chain.getArg(0);
            Drawable d = (Drawable) chain.proceed();
            DrawableHooks.recolor(d, resourceIdAt(ta, idx), 0);
            return d;
        }));

        safe("ta.getDrawableForDensity", () -> module.hook(TypedArray.class.getMethod("getDrawableForDensity", int.class, int.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            TypedArray ta = (TypedArray) chain.getThisObject();
            int idx = (Integer) chain.getArg(0);
            Drawable d = (Drawable) chain.proceed();
            DrawableHooks.recolor(d, resourceIdAt(ta, idx), 0);
            return d;
        }));

        // ---- Resources 取 Drawable（代码里直接调）----
        safe("res.getDrawable(int)", () -> module.hook(Resources.class.getMethod("getDrawable", int.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            Resources r = (Resources) chain.getThisObject();
            Drawable d = (Drawable) chain.proceed();
            if (r != Resources.getSystem()) {
                DrawableHooks.recolor(d, (Integer) chain.getArg(0), 0);
            }
            return d;
        }));

        safe("res.getDrawable(int,Theme)", () -> module.hook(Resources.class.getMethod("getDrawable", int.class, Resources.Theme.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            Resources r = (Resources) chain.getThisObject();
            Drawable d = (Drawable) chain.proceed();
            if (r != Resources.getSystem()) {
                DrawableHooks.recolor(d, (Integer) chain.getArg(0), 0);
            }
            return d;
        }));

        // ---- 主题属性解析（?attr/colorAccent 之类）----
        safe("resolveAttribute", () -> module.hook(Resources.Theme.class.getMethod("resolveAttribute", int.class, TypedValue.class, boolean.class))
                .setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
                    Object result = chain.proceed();
                    if (!Boolean.TRUE.equals(result)) {
                        return result;
                    }
                    TypedValue tv = (TypedValue) chain.getArg(1);
                    if (tv == null) {
                        return result;
                    }
                    int tokenId = Palette.mapIdToTokenId(tv.resourceId);
                    if (tokenId != 0 && tv.type == TypedValue.TYPE_REFERENCE) {
                        tv.resourceId = tokenId;
                        tv.data = tokenId;
                    } else if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT
                            && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                        int byValue = Palette.mapByValue(tv.data);
                        if (byValue != 0) {
                            tv.data = byValue;
                        }
                    }
                    return result;
                }));

        // ---- Paint 直接设色（自绘控件，如 ProgressView）----
        safe("paint.setColor", () -> module.hook(android.graphics.Paint.class
                .getMethod("setColor", int.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            int c = (Integer) chain.getArg(0);
            int m = Palette.mapPaintColor(c);
            return chain.proceed(new Object[]{m != 0 ? m : c});
        }));

        // ---- Canvas 直接填色（自绘背景）----
        safe("canvas.drawColor", () -> module.hook(android.graphics.Canvas.class
                .getMethod("drawColor", int.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            int c = (Integer) chain.getArg(0);
            int m = Palette.mapDrawableColor(0, c);
            if (m != 0) {
                return chain.proceed(new Object[]{m});
            }
            return chain.proceed();
        }));

        // ---- View 背景（很多底色是代码里 setBackgroundColor 设的，不走 inflate）----
        safe("view.setBackgroundColor", () -> module.hook(android.view.View.class.getMethod("setBackgroundColor", int.class))
                .setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
                    int c = (Integer) chain.getArg(0);
                    int m = Palette.mapForBackground(c);
                    return chain.proceed(new Object[]{m != 0 ? m : c});
                }));

        safe("view.setBackground", () -> module.hook(android.view.View.class.getMethod("setBackground", Drawable.class))
                .setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
                    DrawableHooks.recolor((Drawable) chain.getArg(0), 0, 0, true);
                    return chain.proceed();
                }));

        // 很多列表行是 setBackgroundResource(R.drawable.row_xxx) 设的底：drawable 在 Resources 里
        // 已经按「图标」路径处理过了，这里拿到 view 的实际背景再按「背景」重上一次色。
        safe("view.setBackgroundResource", () -> module.hook(android.view.View.class.getMethod("setBackgroundResource", int.class))
                .setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
                    Object r = chain.proceed();
                    try {
                        android.view.View v = (android.view.View) chain.getThisObject();
                        DrawableHooks.recolor(v.getBackground(), (Integer) chain.getArg(0), 0, true);
                    } catch (Throwable ignored) {
                    }
                    return r;
                }));

        safe("view.setBackgroundDrawable", () -> module.hook(android.view.View.class.getMethod("setBackgroundDrawable", Drawable.class))
                .setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
                    DrawableHooks.recolor((Drawable) chain.getArg(0), 0, 0, true);
                    return chain.proceed();
                }));

        // ---- 状态列表 / 渐变 / 纯色 drawable 的迟到设色 ----
        safe("sl.addState", () -> module.hook(android.graphics.drawable.StateListDrawable.class
                .getMethod("addState", int[].class, Drawable.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            DrawableHooks.recolor((Drawable) chain.getArg(1), 0, 0);
            return chain.proceed();
        }));

        safe("gd.setColor", () -> module.hook(android.graphics.drawable.GradientDrawable.class
                .getMethod("setColor", int.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            int c = (Integer) chain.getArg(0);
            int m = Palette.mapForBackground(c);
            return chain.proceed(new Object[]{m != 0 ? m : c});
        }));

        safe("cd.setColor", () -> module.hook(android.graphics.drawable.ColorDrawable.class
                .getMethod("setColor", int.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            int c = (Integer) chain.getArg(0);
            int m = Palette.mapForBackground(c);
            return chain.proceed(new Object[]{m != 0 ? m : c});
        }));

        // ---- 窗口背景（主题引擎/自定义主题会走 Window#setBackgroundDrawable）----
        safe("window.setBackgroundDrawable", () -> module.hook(android.view.Window.class.getMethod("setBackgroundDrawable", Drawable.class))
                .setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
                    Drawable d = (Drawable) chain.getArg(0);
                    DrawableHooks.recolor(d, 0, 0);
                    return chain.proceed();
                }));

        safe("phoneWindow.setBackgroundDrawable", () -> {
            Class<?> pw = Class.forName("com.android.internal.policy.PhoneWindow", false, cl);
            module.hook(pw.getMethod("setBackgroundDrawable", Drawable.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
                Drawable d = (Drawable) chain.getArg(0);
                DrawableHooks.recolor(d, 0, 0);
                return chain.proceed();
            });
        });

        // ---- 兜底：任何 View 挂到窗口时校正一次背景 ----
        safe("view.onAttachedToWindow", () -> module.hook(android.view.View.class.getMethod("onAttachedToWindow"))
                .setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
                    Object r = chain.proceed();
                    android.view.View v = (android.view.View) chain.getThisObject();
                    DrawableHooks.recolor(v.getBackground(), v.getId(), 0, true);
                    return r;
                }));

        // ---- 状态栏 / 导航栏 ----
        safe("setStatusBarColor", () -> module.hook(Window.class.getMethod("setStatusBarColor", int.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            int c = (Integer) chain.getArg(0);
            int m = Palette.mapByValue(c);
            if (m == 0) {
                m = Palette.mapDrawableColor(0, c);
            }
            return chain.proceed(new Object[]{m != 0 ? m : c});
        }));

        safe("setNavigationBarColor", () -> module.hook(Window.class.getMethod("setNavigationBarColor", int.class)).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            int c = (Integer) chain.getArg(0);
            int m = Palette.mapForBackground(c);
            return chain.proceed(new Object[]{m != 0 ? m : c});
        }));
    }

    /** TypedArray 里第 index 个属性指向的资源 ID；拿不到返回 0。 */
    private static int resourceIdAt(TypedArray ta, int index) {
        try {
            return ta.getResourceId(index, 0);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private interface HookReg {
        void run() throws Throwable;
    }

    private static void safe(String name, HookReg r) {
        try {
            r.run();
        } catch (Throwable t) {
            IdmThemeModule.log(4, "hook " + name + " skipped: " + t);
        }
    }

    private static Object mapCsl(ColorStateList csl, int mapped) {
        if (!csl.isStateful()) {
            return ColorStateList.valueOf(mapped);
        }
        // 有状态的颜色列表原样保留，避免丢失 disabled/pressed 状态
        return csl;
    }
}
