package app.chatgpt.flow;

import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import io.github.libxposed.service.XposedService;
import io.github.libxposed.service.XposedServiceHelper;

/** Copies visual preferences to framework storage for use when this app is stopped. */
final class SettingsSync implements XposedServiceHelper.OnServiceListener {
    private static SettingsSync instance;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final SharedPreferences local;
    private XposedService service;

    static SettingsSync connect(SharedPreferences local) {
        if (instance == null) instance = new SettingsSync(local);
        instance.publish();
        return instance;
    }

    private SettingsSync(SharedPreferences local) {
        this.local = local;
        XposedServiceHelper.registerListener(this);
    }

    @Override public void onServiceBind(XposedService connected) {
        main.post(() -> {
            service = connected;
            publish();
        });
    }

    @Override public void onServiceDied(XposedService disconnected) {
        main.post(() -> {
            if (service == disconnected) service = null;
        });
    }

    void publish() {
        if (service == null) return;
        try {
            SharedPreferences remote = service.getRemotePreferences(SettingsProvider.PREFS);
            String snapshot = SettingsProvider.snapshot(local).encode();
            if (!snapshot.equals(remote.getString(AppearanceSettings.REMOTE_KEY, null))) {
                remote.edit().putString(AppearanceSettings.REMOTE_KEY, snapshot).apply();
            }
        } catch (RuntimeException unavailable) {
            // The local settings and the provider remain available if the service is disconnected.
        }
    }
}
