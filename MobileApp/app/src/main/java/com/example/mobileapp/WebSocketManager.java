package com.example.mobileapp;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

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
    private static String receiverID;
    private final String uniqueID = UUID.randomUUID().toString();
    private static Context context;

    private WebSocketManager() {
        client = new OkHttpClient();
    }

    public static synchronized WebSocketManager getInstance() {
        if (instance == null) {
            instance = new WebSocketManager();
        }
        return instance;
    }

    public void setContext(Context context){
        WebSocketManager.context = context;
    }

    public static void setReceiverID(String newReceiverID){
        receiverID = newReceiverID;
    }

    public static String getReceiverID(){
        return receiverID;
    }

    public static String getDeviceID(){
        return instance.uniqueID;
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
        String[] messageParts = message.split("=");
        if(messageParts[0].equals("deviceID"))
            setReceiverID(messageParts[1]);
        else if (message.equals("Collect info")) {
            Intent intent = new Intent(context, collectInfoActivity.class);
            context.startActivity(intent);
        }

    }


}
