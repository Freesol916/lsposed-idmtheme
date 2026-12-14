package io.github.freesol916.idmtheme;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/**
 * G2 连续曲率（squircle）背景。
 *
 * 四角满足超椭圆方程 (|dx|/R)^4 + (|dy|/R)^4 = 1，不是圆弧。
 * 半径默认 24dp；抗锯齿由 Path 填充 + ANTI_ALIAS 保证。
 *
 * 校验值（R=72px）：距底边 dy=6/12/24px 处左边界内缩约 18/11/4px。
 */
public class SquircleDrawable extends Drawable {

    private static final int STEPS_PER_CORNER = 40;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final float radiusPx;
    private final float exponent;   // 2/n，n=4 → 0.5（G2）
    private final Integer outlineColor;
    private final Paint outlinePaint;

    private Path path;
    private Rect pathBounds;
    private int pathColor;

    private int color;

    public SquircleDrawable(int color) {
        this(color, Palette.radiusPx(), Palette.exponentHalf());
    }

    public SquircleDrawable(int color, float radiusPx, float expHalf) {
        this(color, radiusPx, expHalf, null);
    }

    /** 兼容旧签名：只给半径和描边色，指数用当前配置。 */
    public SquircleDrawable(int color, float radiusPx, Integer outlineColor) {
        this(color, radiusPx, Palette.exponentHalf(), outlineColor);
    }

    public SquircleDrawable(int color, float radiusPx, float expHalf, Integer outlineColor) {
        this.color = color;
        this.radiusPx = radiusPx;
        this.exponent = expHalf;
        this.outlineColor = outlineColor;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        if (outlineColor != null) {
            outlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            outlinePaint.setStyle(Paint.Style.STROKE);
            outlinePaint.setStrokeWidth(Math.max(2f, Palette.dp(0.7f)));
            outlinePaint.setColor(outlineColor);
        } else {
            outlinePaint = null;
        }
    }

    public void setFillColor(int color) {
        this.color = color;
        paint.setColor(color);
    }

    public int getFillColor() {
        return color;
    }

    public float getRadiusPx() {
        return radiusPx;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.isEmpty()) {
            return;
        }
        if (path == null || pathBounds == null || !pathBounds.equals(b)) {
            path = buildPath(b, exponent);
            pathBounds = new Rect(b);
        }
        paint.setColor(color);
        canvas.drawPath(path, paint);
        if (outlinePaint != null) {
            canvas.drawPath(path, outlinePaint);
        }
    }

    private Path buildPath(Rect b, float expHalf) {
        float w = b.width();
        float h = b.height();
        float r = Math.min(radiusPx, Math.min(w, h) / 2f);
        float ox = b.left;
        float oy = b.top;

        Path p = new Path();
        // 上边中点起笔，顺时针
        p.moveTo(ox + w / 2f, oy);
        p.lineTo(ox + w - r, oy);
        corner(p, ox + w - r, oy + r, r, 0, expHalf);   // 右上
        p.lineTo(ox + w, oy + h - r);
        corner(p, ox + w - r, oy + h - r, r, 1, expHalf); // 右下
        p.lineTo(ox + r, oy + h);
        corner(p, ox + r, oy + h - r, r, 2, expHalf);   // 左下
        p.lineTo(ox, oy + r);
        corner(p, ox + r, oy + r, r, 3, expHalf);       // 左上
        p.close();
        return p;
    }

    /**
     * 画一段超椭圆角。index: 0 右上, 1 右下, 2 左下, 3 左上。
     * 参数方程 x = R·|cos t|^(2/n), y = R·|sin t|^(2/n)，n=4 即指数 0.5。
     */
    private static void corner(Path p, float cx, float cy, float r, int index, float expHalf) {
        // t 从 π/2 递减到 0，四个角统一按顺时针方向衔接
        for (int i = 1; i <= STEPS_PER_CORNER; i++) {
            double t = (Math.PI / 2.0) * (STEPS_PER_CORNER - i) / STEPS_PER_CORNER;
            float c = (float) Math.pow(Math.cos(t), expHalf);
            float s = (float) Math.pow(Math.sin(t), expHalf);
            float x;
            float y;
            switch (index) {
                case 0: // 右上：顶边 → 右边
                    x = cx + r * c;
                    y = cy - r * s;
                    break;
                case 1: // 右下：右边 → 底边
                    x = cx + r * s;
                    y = cy + r * c;
                    break;
                case 2: // 左下：底边 → 左边
                    x = cx - r * c;
                    y = cy + r * s;
                    break;
                default: // 左上：左边 → 顶边
                    x = cx - r * s;
                    y = cy - r * c;
                    break;
            }
            p.lineTo(x, y);
        }
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
