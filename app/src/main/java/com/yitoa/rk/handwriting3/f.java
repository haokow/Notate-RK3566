package com.yitoa.rk.handwriting3;

import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;

/* compiled from: RKHandWritingManager.java */
/* loaded from: classes2.dex */
final class f implements ViewTreeObserver.OnWindowFocusChangeListener {
    final /* synthetic */ RKHandWritingManager a;

    f(RKHandWritingManager rKHandWritingManager) {
        this.a = rKHandWritingManager;
    }

    @Override // android.view.ViewTreeObserver.OnWindowFocusChangeListener
    public final void onWindowFocusChanged(boolean z) {
        boolean z2;
        boolean z3;
        HandWritingNative handWritingNative;
        HandWritingNative handWritingNative2;
        View view;
        View view2;
        z2 = this.a.a;
        if (z2) {
            Log.d("RKHandWritingManager", "onWindowFocusChanged: ".concat(String.valueOf(z)));
        }
        this.a.j = false;
        if (z) {
            this.a.j = true;
            return;
        }
        z3 = this.a.l;
        if (z3) {
            handWritingNative = RKHandWritingManager.p;
            if (handWritingNative != null) {
                handWritingNative2 = RKHandWritingManager.p;
                if (handWritingNative2.isStarted()) {
                    view = this.a.f;
                    if (view != null) {
                        view2 = this.a.f;
                        view2.invalidate();
                    }
                    this.a.stop();
                }
            }
        }
    }
}
