package com.example.glassesapp;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CameraMetadata;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Base64;
import android.util.Log;
import android.util.Size;
import android.view.Surface;
import android.view.TextureView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LiveCameraActivity extends AppCompatActivity implements WebSocketManager.MessageCallback {

    private TextureView textureView;
    private ImageView imageView;

    private String cameraID;
    private CameraManager cameraManager;
    private CameraDevice cameraDevice;
    private CameraCaptureSession cameraCaptureSession;
    private CaptureRequest.Builder captureRequestBuilder;

    private Size imageDimensions;
    Handler mBackgroundHandler;
    HandlerThread mBackgroundThread;

    WebSocketManager manager;
    private ApiService apiService;

    private int count = 0;
    private boolean isRunning = true;

    private boolean faceIsRunning = false;
    private boolean collectIsRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_live_camera);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initialWork();
    }

    private void initialWork() {
        textureView = findViewById(R.id.textureView);
        imageView = findViewById(R.id.imageView);
        textureView.setSurfaceTextureListener(textureListener);
        cameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        apiService = ApiClient.getClient().create(ApiService.class);
        manager = WebSocketManager.getInstance();
        manager.setContext(this);
        manager.setMessageCallback(this);

    }

    TextureView.SurfaceTextureListener textureListener = new TextureView.SurfaceTextureListener() {
        @Override
        public void onSurfaceTextureAvailable(@NonNull SurfaceTexture surface, int width, int height) {
            try {
                openCamera();
            } catch (CameraAccessException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public void onSurfaceTextureSizeChanged(@NonNull SurfaceTexture surface, int width, int height) {

        }

        @Override
        public boolean onSurfaceTextureDestroyed(@NonNull SurfaceTexture surface) {
            return false;
        }

        @Override
        public void onSurfaceTextureUpdated(@NonNull SurfaceTexture surface) {

        }
    };

    private final CameraDevice.StateCallback stateCallback = new CameraDevice.StateCallback() {
        @Override
        public void onOpened(@NonNull CameraDevice camera) {
            cameraDevice = camera;
            try {
                createCameraPreview();
            } catch (CameraAccessException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public void onDisconnected(@NonNull CameraDevice camera) {
            cameraDevice.close();
        }

        @Override
        public void onError(@NonNull CameraDevice camera, int error) {
            cameraDevice.close();
            cameraDevice = null;
        }
    };

    private String getCameraID() {
        try {
            String[] cameraIdList = cameraManager.getCameraIdList();
            if (cameraIdList.length > 0) {
                return cameraIdList[0];  // Return the first camera ID (usually the rear camera)
            } else {
                return "No camera available";  // No cameras available
            }
        } catch (CameraAccessException e) {
            e.printStackTrace();
            return "No camera available";  // Error accessing the camera
        }
    }

    private void openCamera() throws CameraAccessException {
        cameraID = getCameraID();
        CameraCharacteristics characteristics = cameraManager.getCameraCharacteristics(cameraID);

        StreamConfigurationMap map = characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
        assert map != null;
        imageDimensions = map.getOutputSizes(SurfaceTexture.class)[0];

        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE}, 101);
            return;
        }
        cameraManager.openCamera(cameraID, stateCallback, null);

    }

    private void createCameraPreview() throws CameraAccessException {
        SurfaceTexture texture = textureView.getSurfaceTexture();
        assert texture != null;
        texture.setDefaultBufferSize(imageDimensions.getWidth(), imageDimensions.getHeight());
        @SuppressLint("Recycle") Surface surface = new Surface(texture);

        captureRequestBuilder = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
        captureRequestBuilder.addTarget(surface);


        cameraDevice.createCaptureSession(Arrays.asList(surface), new CameraCaptureSession.StateCallback() {
                    @Override
                    public void onConfigured(@NonNull CameraCaptureSession session) {

                        if (cameraDevice == null) {
                            return;
                        }

                        cameraCaptureSession = session;
                        try {
                            updatePreview();
                            faceRecognitionProcess();

                        } catch (CameraAccessException e) {
                            throw new RuntimeException(e);
                        }

                    }

                    @Override
                    public void onConfigureFailed(@NonNull CameraCaptureSession session) {
                        Toast.makeText(getApplicationContext(), "Configure Changed", Toast.LENGTH_SHORT).show();
                    }

                },
                null
        );
    }

    public void updatePreview() throws CameraAccessException {

        if (cameraDevice == null) {
            return;
        }
        captureRequestBuilder.set(CaptureRequest.CONTROL_MODE, CameraMetadata.CONTROL_MODE_AUTO);

        cameraCaptureSession.setRepeatingRequest(captureRequestBuilder.build(), null, mBackgroundHandler);
    }

    public void faceRecognitionProcess(){
        if(cameraDevice == null){
            return;
        }
        collectIsRunning = false;

        faceIsRunning = true;
        // Start the while loop in a separate thread
        new Thread(() -> {
            while (isRunning && faceIsRunning) {
                // Your code here
                Log.d("MainActivity", "Loop is running...");

                captureFrame();

                try {
                    Thread.sleep(1000); // Sleep for 1 second
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            Log.d("MainActivity", "Loop has ended.");
        }).start();
        Log.d("AddPerson","Hi I end");
    }

    public void startCollectProcess() {
        Log.d("AddPerson","I called");
        if(cameraDevice == null){
            return;
        }

        collectIsRunning = true;

        displayFrame(null);

        // Start the while loop in a separate thread
        new Thread(() -> {
            while (isRunning && count <= 50 && collectIsRunning) {
                // Your code here
                Log.d("AddPerson", "Loop is running...");

                captureFrame();

                try {
                    Thread.sleep(1000); // Sleep for 1 second
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            String receiverID = WebSocketManager.getReceiverID();
            manager.getWebSocket().send(receiverID+":Collect info");

        }).start();

    }

    public void captureFrame() {
        try {
            // Ensure the texture view is available and the camera is active
            if (textureView == null) {
                Log.d("CaptureError","TextureView is null");
                return;
            }
            if (!textureView.isAvailable()) {
                Log.d("CaptureError","TextureView is not available");
                return;
            }
            if (cameraDevice == null) {
                Log.d("CaptureError","Camera is not active");
                return;
            }

            // Get the bitmap from the texture view (current frame)
            Bitmap bitmap = textureView.getBitmap();

            if (bitmap == null) {
                Toast.makeText(this, "Failed to capture frame from TextureView", Toast.LENGTH_SHORT).show();
                return;
            }

            // Convert the bitmap to a byte array
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 60, byteArrayOutputStream); // Adjust the compression level as needed
            byte[] frameData = byteArrayOutputStream.toByteArray();

            // Send the frame to the API
            sendFrameToApi(frameData);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Exception in captureFrame: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    private void sendFrameToApi(byte[] frameData) {
        try {

            // Create a RequestBody for the compressed image
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/jpeg"), frameData);
            MultipartBody.Part body = MultipartBody.Part.createFormData("file", "frame.jpg", requestFile);

            // Send the image to the API
            Call<ApiResponse> call;
            if(faceIsRunning)
                call = apiService.testModel(body);
            else
                call = apiService.collectData(body);

            call.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful()) {
                        if(collectIsRunning)
                            changeCount();
                        else
                            fetchFrameFromApi();
                    } else {
                        Log.e("faceRecognition","Error sending frame: " + response.errorBody());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    Log.e("faceRecognition","Failure sending frame: " + t.getMessage());
                }
            });
        } catch (Exception e) {
            e.printStackTrace(); // It is important to handle exceptions
            Log.e("faceRecognition","Exception sending frame: " + e.getMessage());
        }
    }

    private void changeCount() {
        Call<ApiResponse> call = apiService.getCount();
        Log.d("AddPerson", "Calling changeCount");
        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                if (response.isSuccessful()) {
                    ApiResponse apiResponse = response.body();
                    if (apiResponse != null) {
                        try {
                            count = apiResponse.getCount(); // Check if this conversion is valid
                            Log.d("AddPerson","count "+ count);
                        } catch (NumberFormatException e) {
                            Log.e("AddPerson","Error parsing count "+ count);
                        }
                    }
                } else {
                    Log.e("AddPerson","Error getting count: " + response.errorBody());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                Log.e("AddPerson","Error getting count: " + t.getMessage());
            }
        });

    }

    private void fetchFrameFromApi() {
        Call<ApiResponse> call = apiService.getFrame();
        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String encodedImage = response.body().getResult();
                    byte[] decodedString = Base64.decode(encodedImage, Base64.DEFAULT);
                    Bitmap decodedBitmap = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);


                    displayFrame(decodedBitmap);

                } else {
                    // Log the full error response
                    String errorMessage = "Error fetching frame: " + response.code() + " - " + response.message();
                    try {
                        if (response.errorBody() != null) {
                            errorMessage += " - " + response.errorBody().string();
                        }
                    } catch (IOException e) {
                        errorMessage += " - Error reading error body";
                    }

                    Log.e("faceRecognition",errorMessage);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                Log.e("faceRecognition","Failure fetching frame: " + t.getMessage());
            }
        });
    }


    private void displayFrame(Bitmap bitmap) {
        runOnUiThread(() -> {
            imageView.setImageBitmap(bitmap);
        });
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101){
            if(grantResults[0] == PackageManager.PERMISSION_DENIED){
                Toast.makeText(getApplicationContext(), "Sorry, camera permission is necessary", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        startBackgroundThread();
        if(textureView.isAvailable()){
            try {
                openCamera();
            } catch (CameraAccessException e) {
                throw new RuntimeException(e);
            }
        }
        else {
            textureView.setSurfaceTextureListener(textureListener);
        }
    }

    @Override
    protected void onPause() {
        try {
            stopBackgroundThread();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        super.onPause();
    }

    private void startBackgroundThread(){
        mBackgroundThread = new HandlerThread("Camera Background");
        mBackgroundThread.start();
        mBackgroundHandler = new Handler(mBackgroundThread.getLooper());
    }

    protected void stopBackgroundThread() throws InterruptedException {
        mBackgroundThread.quitSafely();

        mBackgroundThread.join();
        mBackgroundThread = null;
        mBackgroundHandler = null;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Stop the loop when the activity is destroyed
        isRunning = false;
    }

    @Override
    public void onAddPerson(){
        faceIsRunning = false;
        startCollectProcess();
    }
    @Override
    public void onLiveCamera() {
        collectIsRunning = false;
        faceRecognitionProcess();
    }
}