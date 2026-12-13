package com.ios26launcher;

import android.service.notification.NotificationListenerService;

public class NotificationAccess extends NotificationListenerService {
    public static NotificationAccess instance;
    @Override public void onListenerConnected() {
        super.onListenerConnected();
        instance = this;
    }
    @Override public void onListenerDisconnected() {
        instance = null;
        super.onListenerDisconnected();
    }
    @Override public void onDestroy() {
        if (instance == this) instance = null;
        super.onDestroy();
    }
}
