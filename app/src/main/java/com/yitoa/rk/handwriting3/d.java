package com.yitoa.rk.handwriting3;

import android.graphics.Rect;
import android.os.Handler;
import com.yitoa.rk.handwriting3.HandWritingNative;
import java.util.Iterator;
import java.util.List;

/* compiled from: RKHandWritingManager.java */
/* loaded from: classes2.dex */
final class d implements HandWritingNative.a {
    final /* synthetic */ RKHandWritingManager a;

    d(RKHandWritingManager rKHandWritingManager) {
        this.a = rKHandWritingManager;
    }

    @Override // com.yitoa.rk.handwriting3.HandWritingNative.a
    public final void a(HandWritingEvent handWritingEvent) {
        HandWritingNative handWritingNative;
        boolean z;
        boolean z2;
        boolean z3;
        boolean z4;
        boolean z5;
        boolean z6;
        boolean z7;
        Handler handler;
        Runnable runnable;
        Handler handler2;
        Runnable runnable2;
        List list;
        List list2;
        boolean z8;
        boolean z9;
        handWritingNative = RKHandWritingManager.p;
        boolean isStarted = handWritingNative.isStarted();
        z = this.a.n;
        if (z) {
            list = this.a.h;
            synchronized (list) {
                list2 = this.a.h;
                Iterator it = list2.iterator();
                while (it.hasNext()) {
                    if (((Rect) it.next()).contains((int) handWritingEvent.getX(), (int) handWritingEvent.getY())) {
                        z8 = this.a.l;
                        if (z8 && isStarted) {
                            z9 = this.a.m;
                            if (!z9) {
                                this.a.d();
                                handWritingEvent.setAction(1);
                                RKHandWritingManager.a(handWritingEvent);
                            }
                        }
                        return;
                    }
                }
            }
        }
        int action = handWritingEvent.getAction();
        if (isStarted) {
            z6 = this.a.i;
            if (!z6 || action == 10) {
                z7 = this.a.l;
                if (z7) {
                    this.a.d();
                    handWritingEvent.setAction(1);
                    RKHandWritingManager.a(handWritingEvent);
                }
            } else {
                handler = this.a.c;
                runnable = this.a.x;
                handler.removeCallbacks(runnable);
                handler2 = this.a.c;
                runnable2 = this.a.y;
                handler2.removeCallbacks(runnable2);
                RKHandWritingManager.n(this.a);
                RKHandWritingManager.a(handWritingEvent);
            }
        } else {
            z2 = this.a.k;
            if (z2) {
                z3 = this.a.l;
                if (z3) {
                    z4 = this.a.j;
                    if (z4) {
                        z5 = this.a.i;
                        if (z5 && (action == 9 || action == 0 || action == 2)) {
                            this.a.start();
                        }
                    }
                }
            }
        }
        if (!isStarted) {
            handWritingEvent.setAction(1);
            RKHandWritingManager.a(handWritingEvent);
        }
    }
}
