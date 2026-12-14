package io.github.freesol916.idmtheme;

import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import java.util.ArrayDeque;

/**
 * 弹窗侧：G2 连续曲率白卡替换。
 *
 * 时序要点（实测）：
 *  - show() 调用前 decor 还没布局，只能改 window background 和 padding；
 *  - show() 返回时 decor 仍未布局（getWidth/getHeight = 0），必须 post 到下一帧再遍历替换，
 *    否则表现为「只改了 window background，被内容白底盖住」。
 *  - 遍历深度上限 14 层，全屏 MATCH_PARENT 窗口跳过。
 */
public final class DialogHooks {

    private static final int MAX_DEPTH = 14;

    private DialogHooks() {
    }

    public static void beforeShow(Dialog d) {
        try {
            Window w = d.getWindow();
            if (w == null) {
                return;
            }
            if (isFullscreen(w)) {
                return;
            }
            w.setBackgroundDrawable(new SquircleDrawable(Palette.cardColor()));
            View decor = w.getDecorView();
            int inset = Palette.dp(16f);
            decor.setPadding(inset, inset, inset, inset);
        } catch (Throwable t) {
            IdmThemeModule.log(4, "beforeShow failed: " + t);
        }
    }

    public static void afterShow(final Dialog d) {
        try {
            Window w = d.getWindow();
            if (w == null) {
                return;
            }
            final View decor = w.peekDecorView();
            if (decor == null) {
                return;
            }
            decor.post(new Runnable() {
                @Override
                public void run() {
                    apply(d);
                }
            });
            // 有些弹窗在 post 之后还会再 relayout 一次，补一帧
            decor.postDelayed(new Runnable() {
                @Override
                public void run() {
                    apply(d);
                }
            }, 96L);
        } catch (Throwable t) {
            IdmThemeModule.log(4, "afterShow failed: " + t);
        }
    }

    public static void apply(Dialog d) {
        try {
            Window w = d.getWindow();
            if (w == null) {
                return;
            }
            View decor = w.peekDecorView();
            if (decor == null) {
                return;
            }
            int card = Palette.cardColor();
            View target = findCard(decor);
            if (target != null) {
                target.setBackground(new SquircleDrawable(card));
                target.setClipToOutline(false);
            }
            Drawable bg = decor.getBackground();
            if (bg instanceof SquircleDrawable) {
                ((SquircleDrawable) bg).setFillColor(card);
            }
            if (target == null) {
                IdmThemeModule.log(3, "no card view found for " + d.getClass().getName());
            }
        } catch (Throwable t) {
            IdmThemeModule.log(4, "apply failed: " + t);
        }
    }

    private static boolean isFullscreen(Window w) {
        try {
            WindowManager.LayoutParams lp = w.getAttributes();
            return lp.width == ViewGroup.LayoutParams.MATCH_PARENT
                    && lp.height == ViewGroup.LayoutParams.MATCH_PARENT;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** 广度优先找最外层的实色背景视图，即那张白卡。 */
    private static View findCard(View decor) {
        if (!(decor instanceof ViewGroup)) {
            return null;
        }
        ArrayDeque<View> queue = new ArrayDeque<>();
        ArrayDeque<Integer> depths = new ArrayDeque<>();
        queue.add(decor);
        depths.add(0);

        View best = null;
        int bestDepth = Integer.MAX_VALUE;
        long bestArea = 0;

        while (!queue.isEmpty()) {
            View v = queue.poll();
            int depth = depths.poll();
            if (depth > MAX_DEPTH) {
                continue;
            }
            if (v != decor) {
                int w = v.getWidth();
                int h = v.getHeight();
                if (w > 0 && h > 0 && isOpaqueSolid(v)) {
                    long area = (long) w * h;
                    if (depth < bestDepth || (depth == bestDepth && area > bestArea)) {
                        best = v;
                        bestDepth = depth;
                        bestArea = area;
                    }
                }
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                int n = g.getChildCount();
                for (int i = 0; i < n; i++) {
                    View c = g.getChildAt(i);
                    if (c != null) {
                        queue.add(c);
                        depths.add(depth + 1);
                    }
                }
            }
        }
        return best;
    }

    private static boolean isOpaqueSolid(View v) {
        Drawable bg = v.getBackground();
        if (bg == null) {
            return false;
        }
        if (bg instanceof SquircleDrawable) {
            return false;
        }
        int color = 0;
        if (bg instanceof ColorDrawable) {
            color = ((ColorDrawable) bg).getColor();
        } else if (bg instanceof GradientDrawable) {
            GradientDrawable gd = (GradientDrawable) bg;
            try {
                android.content.res.ColorStateList csl = gd.getColor();
                if (csl != null) {
                    color = csl.getDefaultColor();
                }
            } catch (Throwable ignored) {
                return false;
            }
        } else {
            return false;
        }
        int alpha = color >>> 24;
        return alpha >= 0xF0;
    }
}
