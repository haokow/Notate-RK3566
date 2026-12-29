package com.yitoa.rk.handwriting3;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.util.Log;

/* compiled from: RKHandWritingManager.java */
/* loaded from: classes2.dex */
final class b extends BroadcastReceiver {
    final /* synthetic */ RKHandWritingManager a;

    b(RKHandWritingManager rKHandWritingManager) {
        this.a = rKHandWritingManager;
    }

    @Override // android.content.BroadcastReceiver
    public final void onReceive(Context context, Intent intent) {
        boolean z;
        Handler handler;
        String action = intent.getAction();
        z = this.a.a;
        if (z) {
            Log.d("RKHandWritingManager", "action: ".concat(String.valueOf(action)));
        }
        if (action.equals("android.intent.action.SCREEN_ON")) {
            handler = this.a.c;
            handler.postDelayed(new c(this), 1000L);
        } else if (action.equals("android.intent.action.SCREEN_OFF")) {
            this.a.i = false;
        }
    }
}
