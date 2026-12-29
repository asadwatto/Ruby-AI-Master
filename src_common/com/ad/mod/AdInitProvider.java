package com.ad.mod;

import android.app.Activity;
import android.app.Application;
import android.app.Instrumentation;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.ProviderInfo;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class AdInitProvider extends ContentProvider {

    private static volatile boolean startedLoop = false;
    private static volatile boolean instrHooked = false;

    @Override
    public void attachInfo(Context context, ProviderInfo info) {
        try {
            bootEngineSafely(context);
        } catch (Throwable ignored) {
        }
        try {
            super.attachInfo(context, info);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public boolean onCreate() {
        try {
            bootEngineSafely(getContext());
        } catch (Throwable ignored) {
        }
        return true;
    }

    private static void bootEngineSafely(final Context ctx) {
        hookActivityThreadInstrumentation();
        if (ctx != null) {
            try {
                AdBootstrap.start(ctx);
            } catch (Throwable ignored) {
            }
        }
        if (!startedLoop) {
            startedLoop = true;
            final Handler h = new Handler(Looper.getMainLooper());
            final Runnable heartbeat = new Runnable() {
                private int ticks = 0;
                @Override
                public void run() {
                    try {
                        hookActivityThreadInstrumentation();
                        Context targetCtx = ctx;
                        if (targetCtx == null || !(targetCtx.getApplicationContext() instanceof Application)) {
                            Class<?> at = Class.forName("android.app.ActivityThread");
                            Object appObj = at.getMethod("currentApplication").invoke(null);
                            if (appObj instanceof Context) targetCtx = (Context) appObj;
                        }
                        if (targetCtx != null) {
                            AdBootstrap.start(targetCtx);
                        }
                    } catch (Throwable ignored) {
                    }
                    ticks++;
                    // Continuous lightweight watchdog (fast first 20 ticks, then every 1500ms forever)
                    // Guarantees cloned apps (V1, V2, Gemini) show HUD even after long cold-boot loading!
                    h.postDelayed(this, ticks < 20 ? 350L : 1500L);
                }
            };
            h.post(heartbeat);
        }
    }

    private static void hookActivityThreadInstrumentation() {
        if (instrHooked) return;
        try {
            Class<?> atCls = Class.forName("android.app.ActivityThread");
            Method curAtM = atCls.getDeclaredMethod("currentActivityThread");
            curAtM.setAccessible(true);
            Object atObj = curAtM.invoke(null);
            if (atObj == null) return;

            Field fInstr = atCls.getDeclaredField("mInstrumentation");
            fInstr.setAccessible(true);
            Object orig = fInstr.get(atObj);
            if (orig instanceof Instrumentation && !(orig instanceof HookInstrumentation)) {
                fInstr.set(atObj, new HookInstrumentation((Instrumentation) orig));
                instrHooked = true;
            }
        } catch (Throwable ignored) {
        }
    }

    public static class HookInstrumentation extends Instrumentation {
        private final Instrumentation base;

        public HookInstrumentation(Instrumentation base) {
            this.base = base;
        }

        @Override
        public void callActivityOnCreate(Activity activity, Bundle icicle) {
            if (base != null) base.callActivityOnCreate(activity, icicle);
            else super.callActivityOnCreate(activity, icicle);
            try {
                AdBootstrap.start(activity);
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void callActivityOnResume(Activity activity) {
            if (base != null) base.callActivityOnResume(activity);
            else super.callActivityOnResume(activity);
            try {
                AdBootstrap.start(activity);
            } catch (Throwable ignored) {
            }
        }
    }

    @Override public Cursor query(Uri u, String[] p, String s, String[] sa, String so) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] sa) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] sa) { return 0; }
}
