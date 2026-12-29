package com.yitoa.rk.handwriting3;

import android.graphics.Rect;

/* compiled from: RKHandWritingManager.java */
/* loaded from: classes2.dex */
final class h implements Runnable {
    final /* synthetic */ RKHandWritingManager a;

    h(RKHandWritingManager rKHandWritingManager) {
        this.a = rKHandWritingManager;
    }

    @Override // java.lang.Runnable
    public final void run() {
        Rect rect;
        RKHandWritingManager rKHandWritingManager = this.a;
        rect = this.a.g;
        RKHandWritingManager.b(rKHandWritingManager, rect);
    }
}
