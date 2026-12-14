package io.github.freesol916.idmtheme;

import android.app.Dialog;

import io.github.libxposed.api.XposedModule;

/**
 * LibXposed API 102 入口。
 * META-INF/xposed/java_init.list 指向本类；staticScope 由 module.prop 声明。
 */
public class IdmThemeModule extends XposedModule {

    public static final String TAG = "IdmTheme";
    public static final String TARGET = "idm.internet.download.manager.plus";

    private static volatile XposedModule instance;

    @Override
    public void onPackageReady(PackageReadyParam param) {
        super.onPackageReady(param);
        String pkg = param.getPackageName();
        if (!TARGET.equals(pkg)) {
            return;
        }
        instance = this;
        log(3, "loaded into " + pkg + " (api=" + getApiVersion() + ", framework=" + getFrameworkName() + ")");
        try {
            RemoteConfig.AppContext.set(null);
            ThemeHooks.install(this, param.getClassLoader());
            hookDialogShow();
            log(3, "hooks installed");
        } catch (Throwable t) {
            log(6, "install failed", t);
        }
    }

    /** 接收模块 App 推送的取色配置（延迟到拿到 Application context 再注册）。 */
    public static void ensureConfigReceiver(android.content.Context ctx) {
        try {
            android.content.BroadcastReceiver r = new android.content.BroadcastReceiver() {
                @Override
                public void onReceive(android.content.Context c, android.content.Intent i) {
                    if (i == null) {
                        return;
                    }
                    RemoteConfig.push(i.getBooleanExtra("follow", true), i.getIntExtra("color", 0),
                            i.getIntExtra("radius10", 240), i.getIntExtra("n10", 40),
                            i.getBooleanExtra("amoled", false));
                }
            };
            android.content.IntentFilter f = new android.content.IntentFilter("io.github.freesol916.idmtheme.CONFIG");
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                ctx.registerReceiver(r, f, 2 /* RECEIVER_EXPORTED (API 33) */);
            } else {
                ctx.registerReceiver(r, f);
            }
            log(3, "config receiver registered");
        } catch (Throwable t) {
            log(4, "config receiver failed: " + t);
        }
    }

    private void hookDialogShow() throws Throwable {
        hook(Dialog.class.getMethod("show")).setExceptionMode(io.github.libxposed.api.XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
            Dialog d = (Dialog) chain.getThisObject();
            DialogHooks.beforeShow(d);
            Object r = chain.proceed();
            DialogHooks.afterShow(d);
            return r;
        });
    }

    /** LSPosed 远程偏好：模块 App 写的 SharedPreferences 由框架镜像过来。 */
    public static android.content.SharedPreferences remotePrefs(String group) {
        XposedModule m = instance;
        if (m == null) {
            return null;
        }
        try {
            return m.getRemotePreferences(group);
        } catch (Throwable t) {
            log(4, "remotePrefs failed: " + t);
            return null;
        }
    }

    public static void log(int level, String msg) {
        XposedModule m = instance;
        if (m != null) {
            try {
                m.log(level, TAG, msg);
            } catch (Throwable ignored) {
            }
        }
        try {
            switch (level) {
                case 6:
                    android.util.Log.e(TAG, msg);
                    break;
                case 5:
                    android.util.Log.w(TAG, msg);
                    break;
                case 4:
                    android.util.Log.i(TAG, msg);
                    break;
                default:
                    android.util.Log.d(TAG, msg);
                    break;
            }
        } catch (Throwable ignored) {
        }
    }

    public static void log(int level, String msg, Throwable t) {
        XposedModule m = instance;
        if (m != null) {
            try {
                m.log(level, TAG, msg, t);
            } catch (Throwable ignored) {
            }
        }
        try {
            android.util.Log.e(TAG, msg, t);
        } catch (Throwable ignored) {
        }
    }
}
