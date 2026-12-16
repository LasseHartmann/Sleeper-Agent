# Keep Health Services passive listener service, boot receiver, and WorkManager worker
-keep class com.lassehartmann.sleeperagent.health.SleepPassiveListenerService { *; }
-keep class com.lassehartmann.sleeperagent.health.BootCompletedReceiver { *; }
-keep class com.lassehartmann.sleeperagent.health.ReRegisterPassiveWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Keep Health Services PassiveListenerService IPC callbacks and protobuf models
-keepclassmembers class * extends androidx.health.services.client.PassiveListenerService {
    public void onUserActivityInfoReceived(androidx.health.services.client.data.UserActivityInfo);
    public void onPermissionLost();
}
-keep class androidx.health.services.client.proto.** { *; }
-keep class * extends androidx.health.services.client.data.ProtoParcelable { *; }

# Keep Google Play Services / Wearable annotations
-keep class com.google.android.gms.common.annotation.KeepName
-keepnames @com.google.android.gms.common.annotation.KeepName class *
-keepclassmembernames class * {
    @com.google.android.gms.common.annotation.KeepName *;
}
