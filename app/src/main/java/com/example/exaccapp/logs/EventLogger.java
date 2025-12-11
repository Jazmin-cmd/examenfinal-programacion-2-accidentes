package com.example.exaccapp.logs;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EventLogger {

    private static final String TAG = "EventLogger";
    private static final String LOG_FILE_NAME = "event_log.txt";

    public static void logEvent(Context context, String event) {
        String timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        String logMessage = timeStamp + ": " + event;

        // Log to Logcat
        Log.d(TAG, logMessage);

        // Write to log file
        File logFile = new File(context.getFilesDir(), LOG_FILE_NAME);
        try (FileWriter writer = new FileWriter(logFile, true)) {
            writer.append(logMessage).append("\n");
        } catch (IOException e) {
            Log.e(TAG, "Error writing to log file", e);
        }
    }
}
