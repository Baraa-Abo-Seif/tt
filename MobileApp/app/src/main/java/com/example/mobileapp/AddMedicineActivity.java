package com.example.mobileapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddMedicineActivity extends AppCompatActivity {

    Button btnSubmit;
    EditText etMedName;
    EditText etPillsNo;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medicine);

        initialWork();
    }

    private void initialWork() {
        Log.d("flfsefslfesfls","here1");
        btnSubmit = findViewById(R.id.btnMedSubmit);
        etMedName = findViewById(R.id.etMedName);
        etPillsNo = findViewById(R.id.etPillsNo);
        Log.d("flfsefslfesfls","here2");
        apiService = ApiClient.getClient().create(ApiService.class);

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String medName= etMedName.getText().toString();
                String pillsNoText = etPillsNo.getText().toString();
                if(!medName.isEmpty() && !pillsNoText.isEmpty()){
                    try {
                        int pillsNo = Integer.parseInt(pillsNoText);
                        Log.d("flfsefslfesfls","here4");
                        addMed(medName, pillsNo);
                    } catch (NumberFormatException e) {
                        Log.e("flfsefslfesfls", "Invalid number format for pills number");
                    }
                }
            }
        });
    }
    private void addMed(String medName, int pillsNo){
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String token = prefs.getString("access_token", null);
        Log.d("flfsefslfesfls","here5");
        apiService.addMedicine(token, medName, pillsNo).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if(response.isSuccessful()){
                    Log.d("flfsefslfesfls","here6");
                    Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                    startActivity(intent);
                }
                Log.d("flfsefslfesfls","here7");
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable throwable) {
                Log.d("flfsefslfesfls","here7");

            }
        });
    }

}
