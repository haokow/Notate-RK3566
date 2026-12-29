package com.yitoa.rk.handwriting3;

import android.view.View;

/* compiled from: RKHandWritingManager.java */
/* loaded from: classes2.dex */
final class j implements Runnable {
    final /* synthetic */ RKHandWritingManager a;

    j(RKHandWritingManager rKHandWritingManager) {
        this.a = rKHandWritingManager;
    }

    @Override // java.lang.Runnable
    public final void run() {
        View view;
        View view2;
        view = this.a.f;
        if (view != null) {
            view2 = this.a.f;
            view2.invalidate();
        }
    }
}
