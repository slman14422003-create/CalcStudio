package com.calc.app;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

public final class App extends Application {
    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= TRIM_MEMORY_RUNNING_CRITICAL) LocalLlm.get().releaseIfIdle();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        if (android.os.Build.VERSION.SDK_INT >= 31) registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityStarted(android.app.Activity a) {
                final android.view.View content = a.findViewById(android.R.id.content);
                if (content == null) return;
                android.animation.ValueAnimator anim = android.animation.ValueAnimator.ofFloat(24f, 0f);
                anim.setDuration(320);
                anim.addUpdateListener(v -> {
                    float r = (Float) v.getAnimatedValue();
                    content.setRenderEffect(r < 0.5f ? null : android.graphics.RenderEffect.createBlurEffect(r, r, android.graphics.Shader.TileMode.CLAMP));
                });
                anim.start();
            }
            @Override public void onActivityCreated(android.app.Activity a, android.os.Bundle b) {}
            @Override public void onActivityResumed(android.app.Activity a) {}
            @Override public void onActivityPaused(android.app.Activity a) {}
            @Override public void onActivityStopped(android.app.Activity a) {}
            @Override public void onActivitySaveInstanceState(android.app.Activity a, android.os.Bundle b) {}
            @Override public void onActivityDestroyed(android.app.Activity a) {}
        });
        AppCompatDelegate.setDefaultNightMode(Store.nightModeFor(new Store(this).getTheme()));
    }
}
