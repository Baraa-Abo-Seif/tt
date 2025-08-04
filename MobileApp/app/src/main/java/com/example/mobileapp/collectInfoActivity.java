package com.example.mobileapp;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class collectInfoActivity extends AppCompatActivity {

    private ApiService apiService;
    private Button btnSubmit;
    private ALoadingDialog aLoadingDialog;
    private WebSocketManager manager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_collect_info);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initialWork();
    }

    private void initialWork(){
        apiService = ApiClient.getClient().create(ApiService.class);
        btnSubmit = findViewById(R.id.btnSubmit);
        aLoadingDialog = new ALoadingDialog(this);
        btnSubmit.setOnClickListener(view -> trainProcess());
        manager = WebSocketManager.getInstance();
        manager.setContext(this);

    }

    public void trainProcess()
    {
        getInput();
    }

    public void getInput(){
        TextView t = findViewById(R.id.Name);
        String name = t.getText().toString();
        addName(name);
    }


    private void addName(String name){
        apiService.addName(name).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                trainModel();

            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable throwable) {

            }
        });
    }

    private void trainModel() {
        if (isNetworkAvailable()) {
            aLoadingDialog.show();
            apiService.trainModel().enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful()) {
                        aLoadingDialog.dismiss();
                        assert response.body() != null;
                        Toast.makeText(collectInfoActivity.this, response.body().getResult(), Toast.LENGTH_SHORT).show();
                        setRecognizer();
                    } else {
                        Toast.makeText(collectInfoActivity.this, "Failed to train model: " + response.message(), Toast.LENGTH_SHORT).show();
                        Log.e("Failed to train model: " ,response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    aLoadingDialog.dismiss();
                    Toast.makeText(collectInfoActivity.this, "API ERROR: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("API_ERROR", "onFailure: ", t);
                }
            });
        } else {
            Toast.makeText(this, "No network connection available", Toast.LENGTH_SHORT).show();
        }
    }

    private void setRecognizer(){
        apiService.setRecognizer().enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                String receiverID = WebSocketManager.getReceiverID();
                manager.getWebSocket().send(receiverID+":Live camera");
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
                finish();
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable throwable) {

            }
        });
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null;
    }
}