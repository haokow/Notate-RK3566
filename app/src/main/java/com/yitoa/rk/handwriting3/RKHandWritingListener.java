package com.yitoa.rk.handwriting3;

/* loaded from: classes2.dex */
public interface RKHandWritingListener {
    void onRKHandWritingCanvasViewInvalidate();

    void onRKHandWritingEvent(HandWritingEvent handWritingEvent);

    void onRKHandWritingInitState(boolean z);

    void onRKHandWritingInitializing();

    void onRKHandWritingSetBitmapSourceState(boolean z);

    void onRKHandWritingStartState(boolean z);
}
