package com.svalero.saludate.util;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.svalero.saludate.R;

public class HealthReminderWorker extends Worker {

    private static final String TAG = "REMINDER_WORKER";

    public HealthReminderWorker(Context context, WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @Override
    public Result doWork() {
        String itemName = getInputData().getString("item_name");
        Log.d(TAG, "Executing worker to: " + itemName);

        if (itemName == null) {
            Log.e(TAG, "item_name is null");
            return Result.failure();
        }

        createNotificationChannel();

        int permissionStatus = ActivityCompat.checkSelfPermission(
                getApplicationContext(),
                Manifest.permission.POST_NOTIFICATIONS);

        Log.d(TAG, "Permission status POST_NOTIFICATIONS: " + (permissionStatus == PackageManager.PERMISSION_GRANTED ? "GRANTED" : "DENIED"));

        if (permissionStatus != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "No permission POST_NOTIFICATIONS, notification blocked");
            return Result.success();
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                getApplicationContext(),
                getApplicationContext().getString(R.string.notification_channel_id))
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(getApplicationContext().getString(R.string.notification_title))
                .setContentText(getApplicationContext().getString(R.string.notification_body) + " " + itemName)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat manager = NotificationManagerCompat.from(getApplicationContext());

        manager.notify((int) System.currentTimeMillis(), builder.build());
        Log.d(TAG, "Notification sended to: " + itemName);

        return Result.success();
    }

    private void createNotificationChannel() {
        Context context = getApplicationContext();
        NotificationChannel channel = new NotificationChannel(
                context.getString(R.string.notification_channel_id),
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setDescription(context.getString(R.string.notification_channel_description));

        NotificationManager manager = getApplicationContext().getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(channel);
            Log.d(TAG, "Notification channel created");
        }
    }
}