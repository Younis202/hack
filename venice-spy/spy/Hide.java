package com.spy;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

public final class Hide {

    private static final String SUFFIX = ".spy.Launcher";

    private Hide() {}

    public static boolean supported(Context c) {
        try {
            c.getPackageManager().getActivityInfo(alias(c), 0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static ComponentName alias(Context c) {
        return new ComponentName(c.getPackageName(), c.getPackageName() + SUFFIX);
    }

    public static String set(Context c, boolean hidden) {
        if (!supported(c)) return "no alias in manifest";
        try {
            c.getPackageManager().setComponentEnabledSetting(alias(c),
                    hidden ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                           : PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP);
            return hidden ? "hidden" : "visible";
        } catch (Exception e) {
            return "err " + e;
        }
    }
}