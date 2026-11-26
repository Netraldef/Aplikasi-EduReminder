package com.example.edureminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private Button addTaskButton;
    private LinearLayout taskListLayout;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        addTaskButton = findViewById(R.id.addTaskButton);
        taskListLayout = findViewById(R.id.taskListLayout);

        sharedPreferences = getSharedPreferences("edu_reminder", MODE_PRIVATE);

        addTaskButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, TambahTugasActivity.class);
                startActivity(intent);
            }
        });

        loadTaskDetails();
    }

    private void loadTaskDetails() {
        taskListLayout.removeAllViews();

        int taskCount = sharedPreferences.getInt("task_count", 0);

        if (taskCount > 0) {
            for (int i = 0; i < taskCount; i++) {
                String taskName = sharedPreferences.getString("task_" + i + "_name", "");
                String taskDate = sharedPreferences.getString("task_" + i + "_date", "");
                String taskTime = sharedPreferences.getString("task_" + i + "_time", "");

                View taskView = LayoutInflater.from(this).inflate(R.layout.task_item, null);

                TextView taskNameTextView = taskView.findViewById(R.id.taskNameTextView);
                TextView taskDateTextView = taskView.findViewById(R.id.taskDateTextView);
                TextView taskTimeTextView = taskView.findViewById(R.id.taskTimeTextView);
                Switch taskSwitch = taskView.findViewById(R.id.taskSwitch);
                Button deleteButton = taskView.findViewById(R.id.deleteButton);

                taskNameTextView.setText("Tugas: " + taskName);
                taskDateTextView.setText("Tanggal: " + taskDate);
                taskTimeTextView.setText("Waktu: " + taskTime);

                taskSwitch.setChecked(sharedPreferences.getBoolean("task_" + i + "_notif", false));
                int finalI = i;
                taskSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putBoolean("task_" + finalI + "_notif", isChecked);
                    editor.apply();

                    if (isChecked) {
                        setAlarm(finalI);
                    } else {
                        cancelAlarm(finalI);
                    }
                });

                deleteButton.setOnClickListener(v -> deleteTask(finalI));

                taskListLayout.addView(taskView);
            }
        } else {
            TextView noTaskTextView = new TextView(this);
            noTaskTextView.setText("Tidak ada tugas.");
            taskListLayout.addView(noTaskTextView);
        }
    }

    private void deleteTask(int index) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        int taskCount = sharedPreferences.getInt("task_count", 0);

        for (int i = index; i < taskCount - 1; i++) {
            String taskName = sharedPreferences.getString("task_" + (i + 1) + "_name", "");
            String taskDate = sharedPreferences.getString("task_" + (i + 1) + "_date", "");
            String taskTime = sharedPreferences.getString("task_" + (i + 1) + "_time", "");
            boolean taskNotif = sharedPreferences.getBoolean("task_" + (i + 1) + "_notif", false);

            editor.putString("task_" + i + "_name", taskName);
            editor.putString("task_" + i + "_date", taskDate);
            editor.putString("task_" + i + "_time", taskTime);
            editor.putBoolean("task_" + i + "_notif", taskNotif);
        }

        editor.remove("task_" + (taskCount - 1) + "_name");
        editor.remove("task_" + (taskCount - 1) + "_date");
        editor.remove("task_" + (taskCount - 1) + "_time");
        editor.remove("task_" + (taskCount - 1) + "_notif");

        editor.putInt("task_count", taskCount - 1);
        editor.apply();

        loadTaskDetails();
    }

    private void setAlarm(int taskIndex) {
        int taskCount = sharedPreferences.getInt("task_count", 0);

        if (taskCount > taskIndex) {
            // Ambil tanggal dan waktu tugas
            String taskDate = sharedPreferences.getString("task_" + taskIndex + "_date", "");
            String taskTime = sharedPreferences.getString("task_" + taskIndex + "_time", "");
            String taskName = sharedPreferences.getString("task_" + taskIndex + "_name", ""); // Tambahkan nama tugas

            String[] dateParts = taskDate.split("/");
            String[] timeParts = taskTime.split(":");

            int day = Integer.parseInt(dateParts[0]);
            int month = Integer.parseInt(dateParts[1]) - 1; // Calendar menggunakan bulan 0-11
            int year = Integer.parseInt(dateParts[2]);
            int hour = Integer.parseInt(timeParts[0]);
            int minute = Integer.parseInt(timeParts[1]);

            // Set kalender untuk alarm
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, month, day, hour, minute, 0);

            // Set alarm dengan nama tugas sebagai ekstra
            Intent intent = new Intent(this, AlarmReceiver.class);
            intent.putExtra("task_name", taskName); // Tambahkan nama tugas ke Intent
            PendingIntent pendingIntent = PendingIntent.getBroadcast(this, taskIndex, intent, PendingIntent.FLAG_UPDATE_CURRENT);

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        }
    }


    private void cancelAlarm(int taskIndex) {
        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, taskIndex, intent, PendingIntent.FLAG_UPDATE_CURRENT);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }
}
