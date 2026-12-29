package com.yitoa.rk.handwriting3;

import android.graphics.Rect;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import java.util.HashSet;
import java.util.List;

/* compiled from: RKHandWritingManager.java */
/* loaded from: classes2.dex */
final class e implements ViewTreeObserver.OnGlobalLayoutListener {
    final /* synthetic */ RKHandWritingManager a;

    e(RKHandWritingManager rKHandWritingManager) {
        this.a = rKHandWritingManager;
    }

    @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
    public final void onGlobalLayout() {
        boolean z;
        View view;
        Rect rect;
        boolean z2;
        List list;
        List list2;
        View view2;
        List list3;
        List list4;
        List list5;
        View view3;
        View view4;
        View view5;
        boolean z3;
        boolean z4;
        HandWritingNative handWritingNative;
        boolean z5;
        RKHandWritingListener rKHandWritingListener;
        Rect rect2;
        RKHandWritingListener rKHandWritingListener2;
        boolean z6;
        boolean z7;
        z = this.a.a;
        if (z) {
            Log.d("RKHandWritingManager", "ViewTreeObserver onGlobalLayout");
        }
        view = this.a.f;
        if (view == null) {
            z7 = this.a.a;
            if (z7) {
                Log.w("RKHandWritingManager", "canvas view is null");
                return;
            }
            return;
        }
        rect = this.a.g;
        if (rect == null) {
            int[] iArr = new int[2];
            view3 = this.a.f;
            view3.getLocationOnScreen(iArr);
            int i = iArr[0];
            int i2 = iArr[1];
            view4 = this.a.f;
            int width = view4.getWidth() + i;
            view5 = this.a.f;
            int height = view5.getHeight() + i2;
            if (width - i <= 0 || height - i2 <= 0) {
                z3 = this.a.a;
                if (z3) {
                    Log.d("RKHandWritingManager", "get canvas size failed");
                    return;
                }
                return;
            }
            this.a.g = new Rect(i, i2, width, height);
            z4 = this.a.a;
            if (z4) {
                Log.d("RKHandWritingManager", "canvas left: " + i + ", top: " + i2 + ", right: " + width + ", bottom: " + height);
            }
            handWritingNative = RKHandWritingManager.p;
            if (handWritingNative.isInitialized()) {
                z6 = this.a.a;
                if (z6) {
                    Log.d("RKHandWritingManager", "handwriting has already initialized.");
                    return;
                }
                return;
            }
            z5 = this.a.a;
            if (z5) {
                Log.d("RKHandWritingManager", "initializing...");
            }
            rKHandWritingListener = RKHandWritingManager.q;
            if (rKHandWritingListener != null) {
                rKHandWritingListener2 = RKHandWritingManager.q;
                rKHandWritingListener2.onRKHandWritingInitializing();
            }
            RKHandWritingManager rKHandWritingManager = this.a;
            rect2 = this.a.g;
            RKHandWritingManager.b(rKHandWritingManager, rect2);
        }
        z2 = this.a.n;
        if (z2) {
            list = this.a.h;
            synchronized (list) {
                list2 = this.a.h;
                list2.clear();
                RKHandWritingManager rKHandWritingManager2 = this.a;
                view2 = this.a.f;
                rKHandWritingManager2.a(view2.getRootView());
                list3 = this.a.h;
                HashSet hashSet = new HashSet(list3);
                list4 = this.a.h;
                list4.clear();
                list5 = this.a.h;
                list5.addAll(hashSet);
            }
        }
    }
}
