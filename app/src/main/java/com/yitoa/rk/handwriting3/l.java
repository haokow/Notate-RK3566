package com.yitoa.rk.handwriting3;

/* compiled from: RKHandWritingManager.java */
/* loaded from: classes2.dex */
final class l implements Runnable {
    final /* synthetic */ RKHandWritingManager a;

    l(RKHandWritingManager rKHandWritingManager) {
        this.a = rKHandWritingManager;
    }

    @Override // java.lang.Runnable
    public final void run() {
        this.a.stop();
    }
}
