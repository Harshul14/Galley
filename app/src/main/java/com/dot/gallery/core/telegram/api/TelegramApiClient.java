package com.dot.gallery.core.telegram.api;

import com.dot.gallery.core.telegram.data.model.TelegramImage;
import com.dot.gallery.core.telegram.util.Constants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class TelegramApiClient implements TelegramService {
    private final OkHttpClient client;
    private final String botToken;
    private final String chatId;

    public TelegramApiClient() {
        this(Constants.BOT_TOKEN, Constants.CHAT_ID);
    }

    public TelegramApiClient(String botToken, String chatId) {
        this.client = new OkHttpClient();
        this.botToken = botToken;
        this.chatId = chatId;
    }

    @Override
    public void uploadImage(byte[] imageData, final UploadCallback callback) {
        String apiUrl = Constants.TELEGRAM_API_BASE_URL + botToken + "/sendPhoto";
        String fileName = "image_" + System.currentTimeMillis() + ".png";

        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM).addFormDataPart("chat_id", chatId).addFormDataPart("photo", fileName, RequestBody.create(MediaType.parse("image/png"), imageData)) // Use appropriate mime type
                .build();

        Request request = new Request.Builder().url(apiUrl).post(requestBody).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("Upload failed: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseBody = response.body().string();
                    try {
                        JSONObject jsonResponse = new JSONObject(responseBody);
                        if (jsonResponse.getBoolean("ok")) {
                            JSONObject result = jsonResponse.getJSONObject("result");
                            JSONArray photoSizes = result.getJSONArray("photo");
                            JSONObject largestPhoto = photoSizes.getJSONObject(photoSizes.length() - 1);
                            String fileId = largestPhoto.getString("file_id");
                            int messageId = result.getInt("message_id");

                            callback.onSuccess(new TelegramImage(fileId, messageId));
                        } else {
                            callback.onError("Upload failed: " + responseBody);
                        }
                    } catch (JSONException e) {
                        callback.onError("Failed to parse response: " + e.getMessage());
                    }
                } else {
                    callback.onError("Upload failed: " + response.message());
                }
                response.close();
            }
        });
    }

    @Override
    public void getFileInfo(String fileId, final DownloadCallback callback) {
        String getFileUrl = Constants.TELEGRAM_API_BASE_URL + botToken + "/getFile?file_id=" + fileId;

        Request request = new Request.Builder().url(getFileUrl).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("Failed to get file info: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseBody = response.body().string();
                    try {
                        JSONObject jsonResponse = new JSONObject(responseBody);
                        if (jsonResponse.getBoolean("ok")) {
                            JSONObject result = jsonResponse.getJSONObject("result");
                            String filePath = result.getString("file_path");
                            callback.onSuccess(null, filePath);
                        } else {
                            callback.onError("Failed to get file info: " + responseBody);
                        }
                    } catch (JSONException e) {
                        callback.onError("Failed to parse file info: " + e.getMessage());
                    }
                } else {
                    callback.onError("Failed to get file info: " + response.message());
                }
                response.close();
            }
        });
    }

    @Override
    public void downloadFile(String filePath, final DownloadCallback callback) {
        String fileUrl = Constants.TELEGRAM_FILE_BASE_URL + botToken + "/" + filePath;

        Request request = new Request.Builder().url(fileUrl).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("Failed to download file: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    byte[] imageBytes = response.body().bytes();
                    callback.onSuccess(imageBytes, filePath);
                } else {
                    callback.onError("Failed to download file: " + response.message());
                }
                response.close();
            }
        });
    }

    @Override
    public void retrieveImages(final RetrieveImagesCallback callback) {
        String apiUrl = Constants.TELEGRAM_API_BASE_URL + botToken + "/getUpdates";

        Request request = new Request.Builder().url(apiUrl).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("Failed to retrieve images: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseBody = response.body().string();
                    try {
                        JSONObject jsonResponse = new JSONObject(responseBody);
                        if (jsonResponse.getBoolean("ok")) {
                            JSONArray results = jsonResponse.getJSONArray("result");
                            List<TelegramImage> newImages = new ArrayList<>();

                            for (int i = 0; i < results.length(); i++) {
                                JSONObject update = results.getJSONObject(i);
                                if (update.has("message")) {
                                    JSONObject message = update.getJSONObject("message");
                                    if (message.has("photo")) {
                                        int messageId = message.getInt("message_id");
                                        JSONArray photoSizes = message.getJSONArray("photo");
                                        JSONObject largestPhoto = photoSizes.getJSONObject(photoSizes.length() - 1);
                                        String fileId = largestPhoto.getString("file_id");

                                        TelegramImage image = new TelegramImage(fileId, messageId);
                                        newImages.add(image);
                                    }
                                }
                            }

                            callback.onSuccess(newImages);
                        } else {
                            callback.onError("Failed to retrieve images: " + responseBody);
                        }
                    } catch (JSONException e) {
                        callback.onError("Failed to parse response: " + e.getMessage());
                    }
                } else {
                    callback.onError("Failed to retrieve images: " + response.message());
                }
                response.close();
            }
        });
    }
}
