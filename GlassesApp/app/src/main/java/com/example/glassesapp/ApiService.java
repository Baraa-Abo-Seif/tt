package com.example.glassesapp;
import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface ApiService {

    @Multipart
    @POST("/collect/")
    Call<ApiResponse> collectData(@Part MultipartBody.Part file);

    @Multipart
    @POST("/test/")
    Call<ApiResponse> testModel(@Part MultipartBody.Part file);

    @POST("/train/")
    Call<ApiResponse> trainModel();

    @POST("/add_name/{name}")
    Call<ApiResponse> addName(@Path("name") String name);

    @POST("/set_recognizer/")
    Call<ApiResponse> setRecognizer();

    @GET("/get_count/")
    Call<ApiResponse> getCount();

    @GET("/get_frame/")
    Call<ApiResponse> getFrame();

}
