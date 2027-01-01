package com.calc.app;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

public final class GlassRim extends Drawable {

    private final Paint sheen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lens = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final RectF inner = new RectF();
    private final float dp;

    public GlassRim(float density) {
        dp = density;
        lens.setStyle(Paint.Style.STROKE);
        lens.setStrokeWidth(3f * dp);
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(1.1f * dp);
    }

    @Override
    protected void onBoundsChange(Rect b) {
        box.set(b);
        float w = box.width(), h = box.height();
        sheen.setShader(new LinearGradient(0, box.top, 0, box.top + h * 0.6f,
                0x14FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        lens.setShader(new LinearGradient(box.left, box.top, box.left + w, box.top + h,
                new int[]{0x30FFFFFF, 0x08FFFFFF, 0x00FFFFFF, 0x1CFFFFFF},
                new float[]{0f, 0.38f, 0.62f, 1f}, Shader.TileMode.CLAMP));
        rim.setShader(new LinearGradient(box.left, box.top, box.left + w, box.top + h,
                new int[]{0x75FFFFFF, 0x0DFFFFFF, 0x0DFFFFFF, 0x54FFFFFF},
                new float[]{0f, 0.32f, 0.68f, 1f}, Shader.TileMode.CLAMP));
    }

    private void pill(Canvas c, float inset, Paint p) {
        inner.set(box);
        inner.inset(inset, inset);
        float r = Math.min(inner.width(), inner.height()) / 2f;
        c.drawRoundRect(inner, r, r, p);
    }

    @Override
    public void draw(Canvas c) {
        pill(c, 0f, sheen);
        pill(c, 1.5f * dp, lens);
        pill(c, 0.55f * dp, rim);
    }

    @Override
    public void setAlpha(int alpha) {}

    @Override
    public void setColorFilter(ColorFilter filter) {}

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
