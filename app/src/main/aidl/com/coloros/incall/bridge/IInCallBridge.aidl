package com.coloros.incall.bridge;
import com.coloros.incall.bridge.CallStateData;
import com.coloros.incall.bridge.IInCallCallback;
interface IInCallBridge {
    CallStateData getCurrentCallState();
    void registerCallback(IInCallCallback callback);
    void unregisterCallback(IInCallCallback callback);
    void answerCall();
    void rejectCall();
    void disconnectCall();
    void toggleMute(boolean muted);
    void toggleHold(boolean hold);
    void setAudioRoute(int route);
    void playDtmfTone(char digit);
    void stopDtmfTone();
}
