package com.example.glassesapp;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.hardware.camera2.CameraAccessException;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.nearby.messages.MessageListener;

import java.util.UUID;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

public class WebSocketManager {
    private static WebSocketManager instance;
    private WebSocket webSocket;
    private OkHttpClient client;
    private static Context context;
    String uniqueID = UUID.randomUUID().toString();
    private static String receiverID;
    private static MessageCallback messageCallback;

    private WebSocketManager() {
        client = new OkHttpClient();
    }

    public void setContext(Context context) {
        WebSocketManager.context = context;
    }

    public static void setReceiverID(String newReceiverID){
        receiverID = newReceiverID;
    }

    public static String getReceiverID(){
        return receiverID;
    }

    public String getDeviceID(){
        return uniqueID;
    }

    public static synchronized WebSocketManager getInstance() {
        if (instance == null) {
            instance = new WebSocketManager();
        }
        return instance;
    }

    public void connectWebSocket(String url){
        Request request = new Request.Builder().url(url).build();

        WebSocketListener listener = new WebSocketListener() {
            @Override
            public void onOpen(@NonNull WebSocket webSocket, @NonNull Response response) {
                super.onOpen(webSocket, response);
                Log.d("WebSocket", "Connected");
                WebSocketManager.this.webSocket = webSocket;
            }

            @Override
            public void onMessage(@NonNull WebSocket webSocket, @NonNull String text) {
                super.onMessage(webSocket, text);
                Log.d("WebSocket", text);
                handleMessage(text);
            }

            @Override
            public void onClosing(@NonNull WebSocket webSocket, int code, @NonNull String reason) {
                super.onClosing(webSocket, code, reason);
                webSocket.close(code,reason);
                Log.d("WebSocket", "WebSocket closing: " + reason);
            }

            @Override
            public void onFailure(@NonNull WebSocket webSocket, @NonNull Throwable t, @Nullable Response response) {
                super.onFailure(webSocket, t, response);
                Log.e("WebSocket", "WebSocket failure: " + t.getMessage());
            }
        };

        webSocket = client.newWebSocket(request, listener);
    }

    public WebSocket getWebSocket() {
        return webSocket;
    }

    private void handleMessage(String message) {
        if (messageCallback != null) {
            if (message.equals("Add Person")) {
                messageCallback.onAddPerson();  // Trigger add person callback
            } else if (message.equals("Live camera")) {
                messageCallback.onLiveCamera();  // Trigger live camera callback
            } else {
                Log.d("WebSocket", "Unknown message: " + message);
            }
        }
    }

    public void setMessageCallback(MessageCallback callback) {
        WebSocketManager.messageCallback = callback;
    }

    public interface MessageCallback {
        void onAddPerson();  // Method to start the 'Add Person' process
        void onLiveCamera();  // Method to start the 'Live Camera' process
    }

}
