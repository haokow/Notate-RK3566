package com.yitoa.rk.handwriting3;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Process;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import com.yitoa.rk.handwriting3.HandWritingNative;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes2.dex */
public class RKHandWritingManager {
    static RKHandWritingManager o;
    static HandWritingNative p;
    static RKHandWritingListener q;
    Context b;
    WindowManager d;
    ViewTreeObserver e;
    View f;
    boolean a = false;
    Rect g = null;
    List<Rect> h = new ArrayList();
    boolean i = true;
    boolean j = false;
    boolean k = true;
    boolean l = true;
    boolean m = false;
    boolean n = true;
    BroadcastReceiver r = new b(this);
    ViewTreeObserver.OnGlobalLayoutListener s = new e(this);
    ViewTreeObserver.OnWindowFocusChangeListener t = new f(this);
    Runnable u = new g(this);
    Runnable v = new h(this);
    Runnable w = new j(this);
    Runnable x = new k(this);
    Runnable y = new l(this);
    HandWritingNative.a z = new d(this);
    Handler c = new Handler();

    static /* synthetic */ void b(RKHandWritingManager rKHandWritingManager, Rect rect) {
        if (p != null) {
            int rotation = rKHandWritingManager.d.getDefaultDisplay().getRotation();
            if (rKHandWritingManager.a) {
                Log.d("RKHandWritingManager", "orientation: ".concat(String.valueOf(rotation)));
            }
            p.handwriting_rotate(rotation);
        }
        if (rKHandWritingManager.a) {
            Log.d("RKHandWritingManager", "init, sdk version: 3.0.1_20211209");
        }
        if (rect == null) {
            Log.e("RKHandWritingManager", "init failed: canvas rect is null");
            if (q != null) {
                q.onRKHandWritingInitState(false);
                return;
            }
            return;
        }
        boolean handwriting_init = p.handwriting_init(rect);
        if (q == null) {
            return;
        }
        q.onRKHandWritingInitState(handwriting_init);
        if (!handwriting_init) {
            return;
        }
        try {
            int myPid = Process.myPid();
            if (rKHandWritingManager.a) {
                Log.d("RKHandWritingManager", "handwriting app process id: ".concat(String.valueOf(myPid)));
            }
            Intent intent = new Intent("yitoa.intent.action.HANDWRITING_ENABLE");
            intent.putExtra("PID", myPid);
            intent.addFlags(16777216);
            rKHandWritingManager.b.sendBroadcast(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static /* synthetic */ boolean n(RKHandWritingManager rKHandWritingManager) {
        rKHandWritingManager.m = false;
        return false;
    }

    public static RKHandWritingManager getInstance(Context context) {
        RKHandWritingManager rKHandWritingManager;
        synchronized (RKHandWritingManager.class) {
            if (o == null) {
                RKHandWritingManager rKHandWritingManager2 = new RKHandWritingManager(context);
                o = rKHandWritingManager2;
                rKHandWritingManager2.c();
            }
            rKHandWritingManager = o;
        }
        return rKHandWritingManager;
    }

    private void c() {
        if (p != null) {
            p = null;
        }
        HandWritingNative handWritingNative = new HandWritingNative();
        p = handWritingNative;
        handWritingNative.setOnHandWritingEventListener(this.z);
    }

    private RKHandWritingManager(Context context) {
        this.b = context.getApplicationContext();
        this.d = (WindowManager) this.b.getSystemService("window");
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.SCREEN_ON");
        intentFilter.addAction("android.intent.action.SCREEN_OFF");
        this.b.registerReceiver(this.r, intentFilter);
    }

    protected void finalize() throws Throwable {
        this.b.unregisterReceiver(this.r);
        destroy();
        super.finalize();
    }

    public void init(View view, RKHandWritingListener rKHandWritingListener) {
        if (this.a) {
            Log.d("RKHandWritingManager", "init");
        }
        if (view == null || rKHandWritingListener == null) {
            Log.e("RKHandWritingManager", "init failed");
            return;
        }
        if (p == null) {
            c();
        } else if (p.isInitialized()) {
            destroy();
            c();
        }
        this.f = view;
        this.e = this.f.getViewTreeObserver();
        this.e.addOnGlobalLayoutListener(this.s);
        this.e.addOnWindowFocusChangeListener(this.t);
        this.f.requestLayout();
        q = rKHandWritingListener;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void a(View view) {
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                View childAt = viewGroup.getChildAt(i);
                String clsName = childAt.getClass().getName();
                boolean isNonBlockingOverlay =
                        clsName.endsWith(".MinimapView")
                                || clsName.endsWith(".CursorView")
                                || clsName.endsWith(".ErrorBannerView");
                if (childAt != this.f && childAt.getVisibility() == 0 && !isNonBlockingOverlay) {
                    int right = childAt.getRight() - childAt.getLeft();
                    int bottom = childAt.getBottom() - childAt.getTop();
                    int[] iArr = new int[2];
                    childAt.getLocationOnScreen(iArr);
                    int i2 = iArr[0];
                    int i3 = iArr[1];
                    int i4 = i2 + right;
                    int i5 = i3 + bottom;
                    if (this.g.contains(i2, i3, i4, i5) && (right != this.g.width() || bottom != this.g.height())) {
                        this.h.add(new Rect(i2 - this.g.left, i3 - this.g.top, i4 - this.g.left, i5 - this.g.top));
                    }
                    a(childAt);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void d() {
        this.m = true;
        this.c.post(new i(this));
    }

    public void setWindowFocused(boolean z) {
        this.j = z;
    }

    public void setFilterViewEnabled(boolean z) {
        this.n = z;
    }

    public void setDebug(boolean z) {
        this.a = z;
        if (p != null) {
            p.setDebug(this.a);
        }
    }

    public void setEnabled(boolean z) {
        if (this.a) {
            Log.d("RKHandWritingManager", "handwriting enabled: ".concat(String.valueOf(z)));
        }
        this.k = z;
        if (!this.k && p.isStarted()) {
            d();
        }
    }

    public void setAutoModeEnabled(boolean z) {
        if (this.a) {
            Log.d("RKHandWritingManager", "handwriting auto mode: ".concat(String.valueOf(z)));
        }
        this.l = z;
    }

    public boolean getEnabled() {
        return this.k;
    }

    public void setBitmapSource(Bitmap bitmap) {
        if (bitmap == null) {
            Log.e("RKHandWritingManager", "canvas bitmap source can't be null");
            if (q != null) {
                q.onRKHandWritingSetBitmapSourceState(false);
                return;
            }
            return;
        }
        boolean handwriting_setup = p.handwriting_setup(bitmap);
        if (q != null) {
            q.onRKHandWritingSetBitmapSourceState(handwriting_setup);
        }
    }

    public void start() {
        if (this.a) {
            Log.d("RKHandWritingManager", "start handwriting");
        }
        boolean z = false;
        this.m = false;
        if (p != null && p.isInitialized()) {
            z = p.handwriting_start();
        }
        if (q != null) {
            q.onRKHandWritingStartState(z);
        }
    }

    public void stop() {
        if (p != null && !p.isStarted()) {
            return;
        }
        if (this.a) {
            Log.d("RKHandWritingManager", "stop handwriting");
        }
        boolean z = false;
        if (p != null && p.isInitialized()) {
            z = p.handwriting_stop();
        }
        if (q != null) {
            q.onRKHandWritingStartState(z);
        }
    }

    @Deprecated
    public void clear() {
        if (this.a) {
            Log.d("RKHandWritingManager", "clear handwriting");
        }
        if (p != null) {
            p.handwriting_clear();
        }
    }

    public void destroy() {
        if (this.a) {
            Log.d("RKHandWritingManager", "destroy handwriting");
        }
        if (p != null) {
            p.handwriting_destroy();
        }
        try {
            Intent intent = new Intent("yitoa.intent.action.HANDWRITING_DISABLE");
            intent.addFlags(16777216);
            this.b.sendBroadcast(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (this.f != null) {
            this.f.getViewTreeObserver().removeOnGlobalLayoutListener(this.s);
            this.f.getViewTreeObserver().removeOnWindowFocusChangeListener(this.t);
            this.f = null;
        }
        this.e = null;
        this.g = null;
        q = null;
        p = null;
    }

    public void renderRect(Rect rect) {
        if (!p.isStarted()) {
            Log.e("RKHandWritingManager", "handwriting is not started");
            return;
        }
        if (rect == null) {
            Log.e("RKHandWritingManager", "renderRect rect is null");
            return;
        }
        int i = rect.right - rect.left;
        int i2 = rect.bottom - rect.top;
        if (i <= 0 || i2 <= 0) {
            Log.e("RKHandWritingManager", "renderPixels rect size error");
        } else {
            p.handwriting_render_rect(rect);
        }
    }

    public void renderRect(Rect rect, int i) {
        if (!p.isStarted()) {
            Log.e("RKHandWritingManager", "handwriting is not started");
            return;
        }
        if (rect == null) {
            Log.e("RKHandWritingManager", "renderRect rect is null");
            return;
        }
        int i2 = rect.right - rect.left;
        int i3 = rect.bottom - rect.top;
        if (i2 <= 0 || i3 <= 0) {
            Log.e("RKHandWritingManager", "renderRect rect size error");
            return;
        }
        HandWritingNative handWritingNative = p;
        int i4 = -1;
        if (i == -1) {
            i4 = 1;
        } else if (i == -16777216) {
            i4 = 0;
        }
        handWritingNative.handwriting_render_rect(rect, i4);
    }

    public void renderBrush(int i, int i2) {
        renderBrush(i, i2, true);
    }

    public void renderBrush(int i, int i2, boolean z) {
        if (p != null) {
            p.handwriting_render_brush(i, i2 == -1 ? 1 : 0, z);
        }
    }

    static /* synthetic */ void a(HandWritingEvent handWritingEvent) {
        if (q == null) {
            return;
        }
        q.onRKHandWritingEvent(handWritingEvent);
    }
}
