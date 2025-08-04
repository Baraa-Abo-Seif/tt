package com.example.glassesapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.util.UUID;

public class ScannerActivity extends AppCompatActivity {

    private final String tag = "ScannerActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_scanner);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        scanQRCode();
    }

    private void scanQRCode(){
        IntentIntegrator intentIntegrator = new IntentIntegrator(ScannerActivity.this);
        intentIntegrator.setOrientationLocked(true);
        intentIntegrator.setPrompt("Scan a QR Code");
        intentIntegrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
        intentIntegrator.initiateScan();
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        IntentResult intentResult = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);

        if (intentResult != null){
            String contents = intentResult.getContents();
            if(contents != null){
                processQRCodeData(contents);
            }
        }else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void processQRCodeData(String qrData) {
        String[] dataParts = qrData.split("&");

        String userIdPart = dataParts[0];
        String deviceNamePart = dataParts[1];

        String[] userIdInfo = userIdPart.split("=");
        String[] deviceNameInfo = deviceNamePart.split("=");

        if (userIdInfo.length > 1 && userIdInfo[0].equals("user_id")) {
            String scannedUserId = userIdInfo[1];
            Log.d(tag,"Scanned User ID: " + scannedUserId);
            if (deviceNameInfo.length > 1 && deviceNameInfo[0].equals("device_id")) {
                String scannedDeviceID = deviceNameInfo[1];
                Log.d(tag,"Scanned Device id: " + scannedDeviceID);
                connectProcess(scannedUserId, scannedDeviceID);
            } else {
                Log.d(tag,"Invalid Device Name format");
            }
        } else {
            Log.d(tag,"Invalid User ID format");
        }

    }

    private void connectProcess(String scannedUserId, String scannedDeviceId){
        WebSocketManager manager = WebSocketManager.getInstance();
        String deviceId = manager.getDeviceID();
        String url = "ws://192.168.100.55:8000/ws/"+scannedUserId+"/"+deviceId;
        manager.setContext(this);
        manager.connectWebSocket(url);
        manager.getWebSocket().send(scannedDeviceId+":deviceID="+deviceId);
        WebSocketManager.setReceiverID(scannedDeviceId);
        Intent intent = new Intent(ScannerActivity.this, LiveCameraActivity.class);
        startActivity(intent);
    }
}