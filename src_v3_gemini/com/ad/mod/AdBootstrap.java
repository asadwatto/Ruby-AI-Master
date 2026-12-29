package com.ad.mod;

import android.content.Context;

public class AdBootstrap {
    public static void start(Context ctx) {
        AdUltraEngine.init(ctx);
    }
}
