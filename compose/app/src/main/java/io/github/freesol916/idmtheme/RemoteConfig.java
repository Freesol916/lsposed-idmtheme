package io.github.freesol916.idmtheme;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 目标进程侧读取模块设置。
 * 模块进程与目标进程 uid 不同，SharedPreferences 读不到，
 * 优先用模块 App 推送的广播值；拿不到时再试模块 APK 里的只读 ContentProvider。
 * 每次取色都读配置，但带 1 秒缓存，避免 inflate 时每帧跨进程调用。
 */
public final class RemoteConfig {

    public static final String AUTHORITY = "io.github.freesol916.idmtheme.config";

    private static final long CACHE_MS = 1000L;

    private static long lastRead = 0L;
    private static boolean followWallpaper = true;
    private static int customColor = 0;
    private static int radius10 = 240;   // dp*10，默认 24dp
    private static int n10 = 40;         // 曲率指数 n*10，默认 4.0（G2）
    private static boolean amoled = false;
    private static volatile boolean warned = false;

    private static final String CACHE_FILE = "idmtheme.cfg";

    /** 把推送来的配置写到目标自己的 cache 目录，进程重启后还能读到。 */
    private static void persist(Context ctx, boolean follow, int color, int r10, int nn10, boolean aml) {
        try {
            java.io.File f = new java.io.File(ctx.getCacheDir(), CACHE_FILE);
            java.io.FileOutputStream out = new java.io.FileOutputStream(f);
            out.write(("follow=" + (follow ? 1 : 0) + "\ncolor=" + color
                    + "\nradius10=" + r10 + "\nn10=" + nn10 + "\namoled=" + (aml ? 1 : 0) + "\n").getBytes());
            out.close();
        } catch (Throwable ignored) {
        }
    }

    private static boolean loadFromCache(Context ctx) {
        try {
            java.io.File f = new java.io.File(ctx.getCacheDir(), CACHE_FILE);
            if (!f.exists()) {
                return false;
            }
            java.util.Properties p = new java.util.Properties();
            java.io.FileInputStream in = new java.io.FileInputStream(f);
            p.load(in);
            in.close();
            boolean follow = "1".equals(p.getProperty("follow", "1"));
            int color = Integer.parseInt(p.getProperty("color", "0"));
            int r10 = Integer.parseInt(p.getProperty("radius10", "240"));
            int nn10 = Integer.parseInt(p.getProperty("n10", "40"));
            boolean aml = "1".equals(p.getProperty("amoled", "0"));
            if (follow != followWallpaper || color != customColor) {
                Palette.onConfigChanged();
            }
            followWallpaper = follow;
            customColor = color;
            radius10 = r10;
            n10 = nn10;
            amoled = aml;
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** 模块 App 保存后通过广播把配置推给运行中的目标进程。 */
    public static synchronized void push(boolean follow, int color) {
        push(follow, color, radius10, n10, amoled);
    }

    public static synchronized void push(boolean follow, int color, int r10) {
        push(follow, color, r10, n10, amoled);
    }

    public static synchronized void push(boolean follow, int color, int r10, int nn10, boolean aml) {
        if (follow != followWallpaper || color != customColor) {
            Palette.onConfigChanged();
        }
        followWallpaper = follow;
        customColor = color;
        radius10 = r10;
        n10 = nn10;
        amoled = aml;
        lastRead = System.currentTimeMillis();
        Context ctx = AppContext.get();
        if (ctx != null) {
            persist(ctx, follow, color, r10, nn10, aml);
        }
        IdmThemeModule.log(3, "cfg pushed follow=" + follow + " color=#" + String.format("%08x", color));
    }

    private RemoteConfig() {
    }

    private static boolean receiverReady = false;

    public static boolean isFollowWallpaper() {
        refresh();
        return followWallpaper;
    }

    public static int getCustomColor() {
        refresh();
        return customColor;
    }

    public static float getRadiusDp() {
        refresh();
        return radius10 / 10f;
    }

    public static float getExponentN() {
        refresh();
        return n10 / 10f;
    }

    public static boolean isAmoled() {
        refresh();
        return amoled;
    }

    private static synchronized void refresh() {
        long now = System.currentTimeMillis();
        if (now - lastRead < CACHE_MS) {
            return;
        }
        try {
            Context ctx = AppContext.get();
            if (ctx == null) {
                IdmThemeModule.log(4, "cfg: no context yet");
                // 还没有 Application context：不要缓存这次失败，下一次立刻重试
                return;
            }
            if (!receiverReady) {
                receiverReady = true;
                IdmThemeModule.ensureConfigReceiver(ctx);
            }
            android.os.Bundle in = new android.os.Bundle();
            android.os.Bundle out = ctx.getContentResolver().call(
                    android.net.Uri.parse("content://" + AUTHORITY), "get", null, in);
            if (out != null) {
                boolean f = out.getBoolean("follow", true);
                int c = out.getInt("color", 0);
                int r10 = out.getInt("radius10", 240);
                int nn10 = out.getInt("n10", 40);
                boolean aml = out.getBoolean("amoled", false);
                if (f != followWallpaper || c != customColor) {
                    Palette.onConfigChanged();
                }
                IdmThemeModule.log(3, "cfg read follow=" + f + " color=#" + String.format("%08x", c));
                followWallpaper = f;
                customColor = c;
                radius10 = r10;
                n10 = nn10;
                amoled = aml;
                lastRead = now;
            }
        } catch (Throwable t) {
            if (!warned) {
                warned = true;
                IdmThemeModule.log(4, "cfg provider unavailable: " + t);
            }
            if (loadFromCache(AppContext.get())) {
                lastRead = now;
            }
            // 模块被停用/卸载时保持上一次的值，不抛异常；也不缓存失败
        }
    }

    /** 目标进程内的 Application context（避免 hook Activity 链）。 */
    static final class AppContext {
        private static volatile Context cached;

        static Context get() {
            if (cached != null) {
                return cached;
            }
            try {
                Class<?> at = Class.forName("android.app.ActivityThread");
                java.lang.reflect.Method m = at.getMethod("currentApplication");
                Object app = m.invoke(null);
                if (app instanceof Context) {
                    cached = (Context) app;
                }
            } catch (Throwable ignored) {
            }
            return cached;
        }

        static void set(Context c) {
            if (c != null) {
                cached = c.getApplicationContext();
            }
        }
    }
}
