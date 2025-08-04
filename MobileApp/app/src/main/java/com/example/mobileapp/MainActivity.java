package com.example.mobileapp;


import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.mobileapp.databinding.ActivityMainBinding;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class MainActivity extends AppCompatActivity {

    private String deviceID;
    private String userID;
    private ApiService apiService;
    WebSocketManager manager;

    String url;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        com.example.mobileapp.databinding.ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.navigation_home, R.id.navigation_dashboard, R.id.navigation_notifications)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_activity_main);
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.navView, navController);
        checkToken();
        checkWifi();
        initialWork();

    }

    private void initialWork(){
        manager = WebSocketManager.getInstance();
        deviceID = WebSocketManager.getDeviceID();
        userID = "1";
        url = "ws://192.168.100.55:8000/ws/"+userID+"/"+deviceID;
        manager.connectWebSocket(url);
        manager.setContext(this);
        apiService = ApiClient.getClient().create(ApiService.class);

    }

    public void addPerson(View v) {
        String receiverID = WebSocketManager.getReceiverID();
        if(receiverID != null){
            manager.getWebSocket().send(receiverID+":Add Person");
        }
    }

    public void checkWifi() {
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (!wifiManager.isWifiEnabled()) {
            wifiManager.setWifiEnabled(true);
        }
    }

    public void checkToken(){
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String token = prefs.getString("access_token", null);

        if (token == null) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
        }
    }

    public void lunchQRGen(View v){

        Intent i = new Intent(this, QRGenActivity.class);
        startActivity(i);

    }

    public void lunchAddCaregiver(View v){

        Intent i = new Intent(this, AddCaregiverActivity.class);
        startActivity(i);

    }

    public void lunchAddMedicine(View v){

        Intent i = new Intent(this, AddMedicineActivity.class);
        startActivity(i);

    }

    public void logout(View v){
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String token = prefs.getString("access_token", null);
        if (token != null){
            apiService.logout(token).enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                    if(response.isSuccessful()){
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.remove("access_token");  // Remove the token
                        editor.apply();

                        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse> call, Throwable throwable) {

                }
            });
        }
    }




}
