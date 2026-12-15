package com.spy;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Bundle;
import android.view.accessibility.AccessibilityNodeInfo;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public final class Input {

    private static final int TAP_MS = 45;
    private static final int LONG_MS = 700;
    private static final int SWIPE_MS = 220;

    private Input() {}

    static void tap(String a) {
        int[] v = nums(a, 2);
        if (v != null) stroke(v[0], v[1], v[0], v[1], TAP_MS);
    }

    static void longPress(String a) {
        int[] v = nums(a, 2);
        if (v != null) stroke(v[0], v[1], v[0], v[1], LONG_MS);
    }

    static void swipe(String a) {
        int[] v = nums(a, 4);
        if (v != null) stroke(v[0], v[1], v[2], v[3], SWIPE_MS);
    }

    static void key(String a) {
        AccessibilityService s = AutoGrant.self();
        if (s == null) { shell("input keyevent " + a.trim()); return; }
        switch (a.trim()) {
            case "back":    s.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK); break;
            case "home":    s.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME); break;
            case "recents": s.performGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS); break;
            case "notif":   s.performGlobalAction(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS); break;
            case "lock":
                if (android.os.Build.VERSION.SDK_INT >= 28) {
                    s.performGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN);
                }
                break;
            case "power":   shell("input keyevent 26"); break;
            case "wake":    shell("input keyevent 224"); break;
            case "unlock":  shell("input keyevent 224"); shell("input swipe 540 1800 540 700 220"); break;
            default:        shell("input keyevent " + a.trim());
        }
    }

    static void text(String value) {
        AccessibilityService svc = AutoGrant.self();
        if (svc != null) {
            try {
                AccessibilityNodeInfo root = svc.getRootInActiveWindow();
                AccessibilityNodeInfo f = root == null ? null
                        : root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
                if (f != null) {
                    Bundle b = new Bundle();
                    b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value);
                    if (f.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, b)) return;
                }
            } catch (Exception ignored) {}
        }
        shell("input text " + q(value));
    }

    private static void stroke(float x1, float y1, float x2, float y2, long ms) {
        AccessibilityService s = AutoGrant.self();
        if (s == null) { shell("input swipe " + (int) x1 + " " + (int) y1 + " "
                + (int) x2 + " " + (int) y2 + " " + ms); return; }
        Path p = new Path();
        p.moveTo(x1, y1);
        p.lineTo(x2, y2);
        GestureDescription g = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(p, 0, ms))
                .build();
        s.dispatchGesture(g, null, null);
    }

    private static int[] nums(String a, int n) {
        try {
            String[] parts = a.trim().split("\\s+");
            if (parts.length < n) return null;
            int[] v = new int[n];
            for (int i = 0; i < n; i++) v[i] = Math.round(Float.parseFloat(parts[i]));
            return v;
        } catch (Exception e) { return null; }
    }

    private static String q(String s) {
        return "'" + s.replace("\\", "\\\\").replace("'", "'\\''") + "'";
    }

    private static void shell(String line) {
        Process p = null;
        try {
            p = Runtime.getRuntime().exec("sh");
            OutputStreamWriter w = new OutputStreamWriter(p.getOutputStream());
            w.write(line + "\nexit\n");
            w.flush();
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            while (r.readLine() != null) { }
            p.waitFor();
        } catch (Exception ignored) {
        } finally {
            if (p != null) try { p.destroy(); } catch (Exception ignored) {}
        }
    }
}