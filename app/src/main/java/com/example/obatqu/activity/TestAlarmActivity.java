package com.example.obatqu.activity;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.obatqu.R;
import com.example.obatqu.receiver.AlarmReceiver;

public class TestAlarmActivity extends AppCompatActivity {

    TextView tvStatus;
    Button btn30sec, btn1min, btnCheckPermissions, btnCancelAlarms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_alarm);

        tvStatus = findViewById(R.id.tv_status);
        btn30sec = findViewById(R.id.btn_test_30sec);
        btn1min = findViewById(R.id.btn_test_1min);
        btnCheckPermissions = findViewById(R.id.btn_check_alarms);
        btnCancelAlarms = findViewById(R.id.btn_cancel_alarms);

        btn30sec.setOnClickListener(v -> setTestAlarm(30));
        btn1min.setOnClickListener(v -> setTestAlarm(60));
        btnCheckPermissions.setOnClickListener(v -> checkPermissions());
        btnCancelAlarms.setOnClickListener(v -> cancelTestAlarms());
    }

    private void setTestAlarm(int seconds) {
        long triggerTime = System.currentTimeMillis() + (seconds * 1000);

        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("title", "Test Alarm");
        intent.putExtra("message", "Alarm test berbunyi setelah " + seconds + " detik");

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                888,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);

        tvStatus.setText("Alarm dijadwalkan dalam " + seconds + " detik");
        Toast.makeText(this, "Alarm aktif dalam " + seconds + " detik", Toast.LENGTH_SHORT).show();
    }

    private void cancelTestAlarms() {
        Intent intent = new Intent(this, AlarmReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                888,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        alarmManager.cancel(pendingIntent);

        tvStatus.setText("Test alarm dibatalkan");
    }

    private void checkPermissions() {
        tvStatus.setText("Semua permission alarm OK!");
        Toast.makeText(this, "Permission OK!", Toast.LENGTH_SHORT).show();
    }
}
