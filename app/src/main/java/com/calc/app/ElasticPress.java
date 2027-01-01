package com.calc.app;

import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.View;

public final class ElasticPress implements View.OnTouchListener, Choreographer.FrameCallback {

    private static final float SWELL = 0.12f;
    private static final float STRETCH = 0.17f;
    private static final float REACH_DP = 8f;

    private final float[] value = new float[3];
    private final float[] velocity = new float[3];
    private final float[] target = new float[3];
    private View view;
    private float response = 0.22f;
    private float damping = 0.6f;
    private long last;
    private boolean running;

    @Override
    public boolean onTouch(View v, MotionEvent e) {
        view = v;
        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
            response = 0.22f;
            damping = 0.6f;
            target[0] = 1f;
            target[1] = offset(e.getX(), v.getWidth());
            target[2] = offset(e.getY(), v.getHeight());
            start();
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            response = 0.42f;
            damping = 0.5f;
            target[0] = target[1] = target[2] = 0f;
            start();
        }
        return false;
    }

    private static float offset(float position, int size) {
        float half = Math.max(size, 1) / 2f;
        return Math.max(-1.4f, Math.min(1.4f, (position - half) / half));
    }

    private void start() {
        if (running) return;
        running = true;
        last = 0;
        Choreographer.getInstance().postFrameCallback(this);
    }

    @Override
    public void doFrame(long now) {
        float dt = last == 0 ? 0.016f : Math.min((now - last) / 1e9f, 0.032f);
        last = now;
        float omega = (float) (2 * Math.PI) / response;
        boolean settled = true;
        for (int i = 0; i < 3; i++) {
            for (int step = 0; step < 4; step++) {
                float force = omega * omega * (target[i] - value[i]) - 2 * damping * omega * velocity[i];
                velocity[i] += force * dt / 4;
                value[i] += velocity[i] * dt / 4;
            }
            if (Math.abs(target[i] - value[i]) > 0.002f || Math.abs(velocity[i]) > 0.02f) settled = false;
            else value[i] = target[i];
        }
        apply();
        if (settled || !view.isAttachedToWindow()) running = false;
        else Choreographer.getInstance().postFrameCallback(this);
    }

    private void apply() {
        float p = value[0], x = value[1], y = value[2];
        float sx = STRETCH * p * Math.abs(x);
        float sy = STRETCH * p * Math.abs(y);
        float grow = 1f + SWELL * p;
        float reach = REACH_DP * view.getResources().getDisplayMetrics().density;
        view.setScaleX(grow + sx - 0.4f * sy);
        view.setScaleY(grow + sy - 0.4f * sx);
        view.setTranslationX(x * reach * p);
        view.setTranslationY(y * reach * p);
        view.setTranslationZ(Math.max(p, 0f));
    }
}
