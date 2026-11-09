package com.nitsutech.pillscheck.receiver;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.nitsutech.pillscheck.R;
import com.nitsutech.pillscheck.util.AlarmScheduler;
import com.nitsutech.pillscheck.util.PreferenceHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NotificationActionReceiver extends BroadcastReceiver {

    public static final String ACTION_SNOOZE = "com.nitsutech.pillscheck.ACTION_SNOOZE";
    public static final String ACTION_SILENCE_TODAY = "com.nitsutech.pillscheck.ACTION_SILENCE_TODAY";
    public static final String ACTION_DATA_CHANGED = "com.nitsutech.pillscheck.DATA_CHANGED";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.cancel(ReminderAlarmReceiver.NOTIFICATION_ID);
        }

        PreferenceHelper prefs = new PreferenceHelper(context);
        String action = intent.getAction();

        if (ACTION_SNOOZE.equals(action)) {
            AlarmScheduler.scheduleSnooze(context, prefs.getRepeatIntervalMinutes());
            Toast.makeText(context, R.string.notif_snoozed_toast, Toast.LENGTH_SHORT).show();
        } else if (ACTION_SILENCE_TODAY.equals(action)) {
            String todayStr = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            prefs.setSilencedDate(todayStr);
            AlarmScheduler.scheduleNextReminder(context);
            Toast.makeText(context, R.string.notif_silenced_toast, Toast.LENGTH_SHORT).show();
            notifyUiChanged(context);
        }
    }

    private void notifyUiChanged(Context context) {
        Intent updateIntent = new Intent(ACTION_DATA_CHANGED);
        updateIntent.setPackage(context.getPackageName());
        context.sendBroadcast(updateIntent);
    }
}
