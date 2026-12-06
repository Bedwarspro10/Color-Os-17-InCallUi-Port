package com.coloros.incall.bridge;
import com.coloros.incall.bridge.CallStateData;
interface IInCallCallback {
    void onCallStateChanged(in CallStateData state);
    void onCallEnded();
}
