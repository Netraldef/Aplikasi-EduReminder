package com.example.edureminder;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TimePicker;

import androidx.appcompat.app.AppCompatActivity;

public class TambahTugasActivity extends AppCompatActivity {

    private EditText taskNameEditText;
    private DatePicker datePicker;
    private TimePicker timePicker;
    private Button saveButton;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_tugas);

        // Inisialisasi elemen
        taskNameEditText = findViewById(R.id.taskNameEditText);
        datePicker = findViewById(R.id.datePicker);
        timePicker = findViewById(R.id.timePicker);
        saveButton = findViewById(R.id.saveButton);

        // Set format TimePicker menjadi 24 jam
        timePicker.setIs24HourView(true); // Membuat timePicker menjadi 24 jam

        // SharedPreferences untuk menyimpan data tugas
        sharedPreferences = getSharedPreferences("edu_reminder", MODE_PRIVATE);

        // Simpan tombol aksi
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveTask();
            }
        });
    }

    private void saveTask() {
        // Ambil data dari input pengguna
        String taskName = taskNameEditText.getText().toString();
        int day = datePicker.getDayOfMonth();
        int month = datePicker.getMonth();
        int year = datePicker.getYear();
        int hour = timePicker.getCurrentHour();
        int minute = timePicker.getCurrentMinute();

        // Simpan data tugas ke SharedPreferences
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // Ambil jumlah tugas yang sudah ada
        int taskCount = sharedPreferences.getInt("task_count", 0);

        // Simpan tugas baru
        editor.putString("task_" + taskCount + "_name", taskName);
        editor.putString("task_" + taskCount + "_date", day + "/" + (month + 1) + "/" + year);  // month+1 karena dimulai dari 0
        editor.putString("task_" + taskCount + "_time", hour + ":" + minute);
        editor.putBoolean("task_" + taskCount + "_notif", false); // Default tanpa notifikasi
        editor.putInt("task_count", taskCount + 1); // Update jumlah tugas
        editor.apply();

        // Kembali ke halaman utama setelah menyimpan
        Intent intent = new Intent(TambahTugasActivity.this, MainActivity.class);
        startActivity(intent);
        finish(); // Menutup activity saat ini
    }
}
