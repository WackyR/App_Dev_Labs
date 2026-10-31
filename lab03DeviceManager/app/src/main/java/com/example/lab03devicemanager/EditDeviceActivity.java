package com.example.lab03devicemanager;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class EditDeviceActivity extends AppCompatActivity {

    private static final String TAG = "EditDeviceActivityLC";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate");
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_device);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText nameInput = findViewById(R.id.etDeviceName);
        EditText batteryInput = findViewById(R.id.etBattery);

        String receivedName = getIntent().getStringExtra(MainActivity.EXTRA_DEVICE_NAME);
        int receivedBattery = getIntent().getIntExtra(MainActivity.EXTRA_BATTERY, 0);

        nameInput.setText(receivedName == null ? "" : receivedName);
        batteryInput.setText(String.valueOf(receivedBattery));

        Button btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(view -> {
            String updatedName = nameInput.getText().toString().trim();
            String batteryText = batteryInput.getText().toString().trim();

            if (updatedName.isEmpty()) {
                nameInput.setError(getString(R.string.error_device_name_required));
                nameInput.requestFocus();
                return;
            }

            int updatedBattery;
            try {
                updatedBattery = Integer.parseInt(batteryText);
            } catch (NumberFormatException ex) {
                batteryInput.setError(getString(R.string.error_battery_invalid));
                batteryInput.requestFocus();
                return;
            }

            if (updatedBattery < 0 || updatedBattery > 100) {
                batteryInput.setError(getString(R.string.error_battery_range));
                batteryInput.requestFocus();
                return;
            }

            Intent resultData = new Intent();
            resultData.putExtra(MainActivity.EXTRA_DEVICE_NAME, updatedName);
            resultData.putExtra(MainActivity.EXTRA_BATTERY, updatedBattery);
            setResult(RESULT_OK, resultData);
            finish();
        });

        Button btnCancel = findViewById(R.id.btnCancel);
        btnCancel.setOnClickListener(view -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
    }

    @Override
    protected void onPause() {
        Log.d(TAG, "onPause");
        super.onPause();
    }

    @Override
    protected void onStop() {
        Log.d(TAG, "onStop");
        super.onStop();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart");
    }

    @Override
    protected void onDestroy() {
        Log.d(TAG, "onDestroy");
        super.onDestroy();
    }
}
