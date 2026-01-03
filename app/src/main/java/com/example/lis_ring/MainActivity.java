package com.example.lis_ring;

import static com.example.lis_ring.NFCClass.getURL;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.nfc.NfcAdapter;
import android.os.Bundle;
import android.text.Editable;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    // MAIN
    public static Context context;
    public static TextView textView;

    // NFC
    public static NfcAdapter mNfcAdapter;

    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        context = this;

        requestPermissions();

        // MAIN
        textView = findViewById(R.id.mainText);

        Button btn = findViewById(R.id.mainBtn);
        btn.setOnClickListener(v -> saveCode() );

        Button test = findViewById(R.id.mainTest);
        test.setOnClickListener(v -> {
            getURL("key", "ring_test");
            textView.setText("Testing");
        });

        // CODE
        Params.code = getCode();

        // NFC
        mNfcAdapter = NfcAdapter.getDefaultAdapter(this);
        NFCClass.handleIntent(getIntent(), this);
    }

    // PASSWORD
    private void saveCode() {
        EditText input = findViewById(R.id.mainInput);
        String c = input.getText().toString();

        Log.e("NEW CODE", c);
        textView.setText("New code: " + c);

        try (FileOutputStream fileOutputStream = openFileOutput("Code.txt", Context.MODE_PRIVATE)) {
            fileOutputStream.write(c.getBytes());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getCode() {
        String c = "";

        try {
            InputStream inputS = new FileInputStream(getFilesDir() + "/" + "Code.txt");
            BufferedReader bufferReaderQuery = new BufferedReader(new InputStreamReader(inputS));

            while (bufferReaderQuery.ready())
                c = bufferReaderQuery.readLine();

        } catch (Exception e) {
            e.printStackTrace();
        }

        Log.e("GET CODE", c);
        textView.setText("Code: " + c);

        return c;
    }

    // PERMISSIONS
    private void requestPermissions() {
        List<String> permissionsToRequest = new ArrayList<>();

        for (String permission : Params.permissions)
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED)
                permissionsToRequest.add(permission);

        if (!permissionsToRequest.isEmpty())
            ActivityCompat.requestPermissions(
                    this, permissionsToRequest.toArray(new String[0]), 101
            );
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 101) {
            List<String> deniedPermissions = new ArrayList<>();

            for (int i = 0; i < permissions.length; i++)
                if (grantResults[i] != PackageManager.PERMISSION_GRANTED)
                    deniedPermissions.add(permissions[i]);
        }
    }
}