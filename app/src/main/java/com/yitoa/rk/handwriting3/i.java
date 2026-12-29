package com.yitoa.rk.handwriting3;

import android.os.Handler;
import android.view.View;

/* compiled from: RKHandWritingManager.java */
/* loaded from: classes2.dex */
final class i implements Runnable {
    final /* synthetic */ RKHandWritingManager a;

    i(RKHandWritingManager rKHandWritingManager) {
        this.a = rKHandWritingManager;
    }

    @Override // java.lang.Runnable
    public final void run() {
        RKHandWritingListener rKHandWritingListener;
        View view;
        Handler handler;
        Runnable runnable;
        Handler handler2;
        Runnable runnable2;
        Handler handler3;
        Runnable runnable3;
        View view2;
        RKHandWritingListener rKHandWritingListener2;
        rKHandWritingListener = RKHandWritingManager.q;
        if (rKHandWritingListener != null) {
            rKHandWritingListener2 = RKHandWritingManager.q;
            rKHandWritingListener2.onRKHandWritingCanvasViewInvalidate();
        }
        view = this.a.f;
        if (view != null) {
            view2 = this.a.f;
            view2.invalidate();
        }
        handler = this.a.c;
        runnable = this.a.w;
        handler.postDelayed(runnable, 300L);
        handler2 = this.a.c;
        runnable2 = this.a.x;
        handler2.postDelayed(runnable2, 500L);
        handler3 = this.a.c;
        runnable3 = this.a.y;
        handler3.postDelayed(runnable3, 800L);
    }
}
