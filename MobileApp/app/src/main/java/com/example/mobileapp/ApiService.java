package com.example.mobileapp;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface ApiService {


    @POST("/train/")
    Call<ApiResponse> trainModel();

    @POST("/add_name/{name}")
    Call<ApiResponse> addName(@Path("name") String name);

    @POST("/set_recognizer/")
    Call<ApiResponse> setRecognizer();


    @POST("/create_account/{username}/{password}/{email}")
    Call<ApiResponse> createAccount(
            @Path("username") String username,
            @Path("password") String password,
            @Path("email") String email
    );

    @POST("/login/{username}/{password}")
    Call<ApiResponse> login(
            @Path("username") String username,
            @Path("password") String password
    );

    @POST("/logout/{token}")
    Call<ApiResponse> logout(@Path("token") String token);

    @Multipart
    @POST("/add_care_giver")
    Call<ApiResponse> addCareGiver(
            @Part("token") RequestBody token,
            @Part("name") RequestBody name,
            @Part("email") RequestBody email,
            @Part("number") RequestBody number,
            @Part MultipartBody.Part file
    );

    @POST("/add_medicine/{token}/{med_name}/{pills_no}")
    Call<ApiResponse> addMedicine(
            @Path("token") String token,
            @Path("med_name") String med_name,
            @Path("pills_no") int pills_no
    );
}
