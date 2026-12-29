package com.yitoa.rk.handwriting3;

import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes2.dex */
public class HandWritingEvent implements Parcelable {
    public static final int ACTION_DOWN = 0;
    public static final int ACTION_HOVER_ENTER = 9;
    public static final int ACTION_HOVER_EXIT = 10;
    public static final int ACTION_MOVE = 2;
    public static final int ACTION_UNKNOWN = -1;
    public static final int ACTION_UP = 1;
    public static final Parcelable.Creator<HandWritingEvent> CREATOR = new a();
    private int action;
    private int button_state;
    private float pressure;
    private int type;
    private boolean valid;
    private float x;
    private float y;

    public int getToolType() {
        return this.type;
    }

    public int getButtonState() {
        return this.button_state;
    }

    public int getAction() {
        return this.action;
    }

    public float getX() {
        return this.x;
    }

    public float getY() {
        return this.y;
    }

    public float getPressure() {
        return this.pressure;
    }

    public boolean getValid() {
        return this.valid;
    }

    public HandWritingEvent() {
        this.type = 2;
        this.button_state = 0;
        this.action = -1;
        this.x = 0.0f;
        this.y = 0.0f;
        this.pressure = 0.0f;
        this.valid = false;
    }

    public HandWritingEvent(int i, int i2, int i3, float f, float f2, float f3, boolean z) {
        this.type = i;
        this.button_state = i2;
        this.action = i3;
        this.x = f;
        this.y = f2;
        this.pressure = f3;
        this.valid = z;
    }

    public void setToolType(int i) {
        this.type = i;
    }

    public void setButtonState(int i) {
        this.button_state = i;
    }

    public void setAction(int i) {
        this.action = i;
    }

    public void setX(float f) {
        this.x = f;
    }

    public void setY(float f) {
        this.y = f;
    }

    public void setPressure(float f) {
        this.pressure = f;
    }

    public void setValid(boolean z) {
        this.valid = z;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.type);
        parcel.writeInt(this.button_state);
        parcel.writeInt(this.action);
        parcel.writeFloat(this.x);
        parcel.writeFloat(this.y);
        parcel.writeFloat(this.pressure);
        parcel.writeInt(this.valid ? 1 : 0);
    }

    public void readFromParcel(Parcel parcel) {
        this.type = parcel.readInt();
        this.button_state = parcel.readInt();
        this.action = parcel.readInt();
        this.x = parcel.readFloat();
        this.y = parcel.readFloat();
        this.pressure = parcel.readFloat();
        this.valid = parcel.readInt() != 0;
    }
}
