# Keep WearableListenerService entry point registered in AndroidManifest.xml
-keep class com.lassehartmann.sleeperagent.wear.SleeperWearListenerService { *; }

# Keep Google Play Services / Wearable Data Layer public APIs & annotations
-keep class com.google.android.gms.common.annotation.KeepName
-keepnames @com.google.android.gms.common.annotation.KeepName class *
-keepclassmembernames class * {
    @com.google.android.gms.common.annotation.KeepName *;
}
-keepclassmembers class * extends com.google.android.gms.wearable.WearableListenerService {
    public void onMessageReceived(com.google.android.gms.wearable.MessageEvent);
    public void onDataChanged(com.google.android.gms.wearable.DataEventBuffer);
}
