package com.example.mobileapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.Objects;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Response;

public class AddCaregiverActivity extends AppCompatActivity {

    Button btnSubmit;
    Button btnGallery;
    EditText etName;
    EditText etEmail;
    EditText etNumber;
    ImageView imageView;

    private ApiService apiService;

    private static final int PICK_IMAGE = 3;
    private Uri selectedImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_caregiver);

        initialWork();

    }

    private void initialWork() {
        btnSubmit = findViewById(R.id.btnSubmit);
        btnGallery = findViewById(R.id.btnGalley);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etNumber = findViewById(R.id.etPhone);
        imageView = findViewById(R.id.imageView);

        apiService = ApiClient.getClient().create(ApiService.class);

        btnGallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, PICK_IMAGE);
            }
        });


        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                collectInfo();
            }
        });

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // Check if the request code and result code are as expected
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            selectedImage = data.getData();
            ImageView imageView = findViewById(R.id.imageView);
            imageView.setImageURI(selectedImage);
        }
    }

    private void collectInfo() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String token = prefs.getString("access_token", null);
        String name = etName.getText().toString();
        String email = etEmail.getText().toString();
        String number = etNumber.getText().toString();

        RequestBody tokenPart = RequestBody.create(MultipartBody.FORM, token);
        RequestBody namePart = RequestBody.create(MultipartBody.FORM, name);
        RequestBody emailPart = RequestBody.create(MultipartBody.FORM, email);
        RequestBody numberPart = RequestBody.create(MultipartBody.FORM, number);

        MultipartBody.Part filePart;

        if (selectedImage != null) {
            File imageFile = new File(Objects.requireNonNull(getRealPathFromURI(selectedImage)));
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageFile);
            filePart = MultipartBody.Part.createFormData("file", imageFile.getName(), requestFile);
        } else {
            Bitmap bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.default_image);

            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
            byte[] imageBytes = byteArrayOutputStream.toByteArray();

            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageBytes);
            filePart = MultipartBody.Part.createFormData("file", "default_image.jpg", requestFile);
        }

        apiService.addCareGiver(tokenPart, namePart, emailPart, numberPart, filePart).enqueue(new retrofit2.Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful()) {
                    Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                    startActivity(intent);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable throwable) {

            }
        });
    }



    private String getRealPathFromURI(Uri contentUri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        Cursor cursor = getContentResolver().query(contentUri, projection, null, null, null);
        if (cursor != null) {
            int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            String filePath = cursor.getString(columnIndex);
            cursor.close();
            return filePath;
        }
        return null;
    }

    
}




