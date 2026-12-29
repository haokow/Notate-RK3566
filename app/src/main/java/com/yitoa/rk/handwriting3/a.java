package com.yitoa.rk.handwriting3;

import android.os.Parcel;
import android.os.Parcelable;

/* compiled from: HandWritingEvent.java */
/* loaded from: classes2.dex */
final class a implements Parcelable.Creator<HandWritingEvent> {
    a() {
    }

    @Override // android.os.Parcelable.Creator
    public final /* bridge */ /* synthetic */ HandWritingEvent[] newArray(int i) {
        return new HandWritingEvent[i];
    }

    @Override // android.os.Parcelable.Creator
    public final /* synthetic */ HandWritingEvent createFromParcel(Parcel parcel) {
        HandWritingEvent handWritingEvent = new HandWritingEvent();
        handWritingEvent.readFromParcel(parcel);
        return handWritingEvent;
    }
}
