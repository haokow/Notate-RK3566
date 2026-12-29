package com.yitoa.rk.handwriting3;

import android.graphics.Bitmap;
import android.graphics.Rect;
import android.util.Log;
import java.lang.ref.WeakReference;

/* loaded from: classes2.dex */
public class HandWritingNative {
    private static final String TAG = "HandWritingNative";
    private a mOnHandWritingEventListener;
    private long mPtr;
    private boolean mIsHandWritingInited = false;
    private boolean mIsHandWritingSetup = false;
    private boolean mIsHandWritingStarted = false;
    private HandWritingEvent mHandWritingEvent = new HandWritingEvent();

    public interface a {
        void a(HandWritingEvent handWritingEvent);
    }

    protected native void native_debug(long j, boolean z);

    protected native void native_handwriting_clear(long j);

    protected native void native_handwriting_destroy(long j);

    protected native boolean native_handwriting_init(long j, Rect rect);

    protected native void native_handwriting_render_brush_color(long j, int i, int i2, boolean z);

    protected native void native_handwriting_render_rect(long j, Rect rect);

    protected native void native_handwriting_render_rect_color(long j, Rect rect, int i);

    protected native void native_handwriting_rotate(long j, int i);

    protected native boolean native_handwriting_screen_shot_start(long j, int i, boolean z, boolean z2);

    protected native boolean native_handwriting_screen_shot_stop(long j);

    protected native boolean native_handwriting_setup(long j, Bitmap bitmap);

    protected native boolean native_handwriting_start(long j);

    protected native boolean native_handwriting_stop(long j);

    protected native long native_init(Object obj);

    static {
        System.loadLibrary("handwriting_jni");
    }

    public void setOnHandWritingEventListener(a aVar) {
        this.mOnHandWritingEventListener = aVar;
    }

    public HandWritingNative() {
        this.mPtr = 0L;
        this.mPtr = native_init(new WeakReference(this));
    }

    public void setDebug(boolean z) {
        native_debug(this.mPtr, z);
    }

    public boolean isInitialized() {
        return this.mIsHandWritingInited;
    }

    public boolean isStarted() {
        return this.mIsHandWritingStarted;
    }

    public boolean handwriting_init(Rect rect) {
        this.mIsHandWritingInited = native_handwriting_init(this.mPtr, rect);
        return this.mIsHandWritingInited;
    }

    public boolean handwriting_setup(Bitmap bitmap) {
        this.mIsHandWritingSetup = native_handwriting_setup(this.mPtr, bitmap);
        return this.mIsHandWritingSetup;
    }

    public boolean handwriting_start() {
        this.mIsHandWritingStarted = native_handwriting_start(this.mPtr);
        return this.mIsHandWritingStarted;
    }

    public boolean handwriting_stop() {
        this.mIsHandWritingStarted = native_handwriting_stop(this.mPtr);
        return this.mIsHandWritingStarted;
    }

    public void handwriting_clear() {
        native_handwriting_clear(this.mPtr);
    }

    public void handwriting_destroy() {
        this.mIsHandWritingStarted = false;
        this.mIsHandWritingInited = false;
        native_handwriting_destroy(this.mPtr);
    }

    public void handwriting_rotate(int i) {
        native_handwriting_rotate(this.mPtr, i);
    }

    public void handwriting_render_rect(Rect rect) {
        native_handwriting_render_rect(this.mPtr, rect);
    }

    public void handwriting_render_rect(Rect rect, int i) {
        native_handwriting_render_rect_color(this.mPtr, rect, i);
    }

    public void handwriting_render_brush(int i, int i2, boolean z) {
        native_handwriting_render_brush_color(this.mPtr, i, i2, z);
    }

    public boolean handwriting_screen_shot_start(int i, boolean z, boolean z2) {
        return native_handwriting_screen_shot_start(this.mPtr, i, z, z2);
    }

    public boolean handwriting_screen_shot_stop() {
        return native_handwriting_screen_shot_stop(this.mPtr);
    }

    private static void postEventFromNative(Object obj, int i, int i2, int i3, float f, float f2, float f3, boolean z) {
        HandWritingNative handWritingNative = (HandWritingNative) ((WeakReference) obj).get();
        if (handWritingNative == null) {
            Log.e(TAG, "get native reference failed");
            return;
        }
        if (handWritingNative.mOnHandWritingEventListener != null) {
            handWritingNative.mHandWritingEvent.setToolType(i);
            handWritingNative.mHandWritingEvent.setButtonState(i2);
            handWritingNative.mHandWritingEvent.setAction(i3);
            handWritingNative.mHandWritingEvent.setX(f);
            handWritingNative.mHandWritingEvent.setY(f2);
            handWritingNative.mHandWritingEvent.setPressure(f3);
            handWritingNative.mHandWritingEvent.setValid(z);
            handWritingNative.mOnHandWritingEventListener.a(handWritingNative.mHandWritingEvent);
        }
    }

    private static void postJpegDataFromNative(Object obj, byte[] bArr) {
        if (((HandWritingNative) ((WeakReference) obj).get()) == null) {
            Log.e(TAG, "get native reference failed");
        }
    }
}
