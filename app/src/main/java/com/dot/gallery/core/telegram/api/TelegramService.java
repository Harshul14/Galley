package com.dot.gallery.core.telegram.api;

import com.dot.gallery.core.telegram.data.model.TelegramImage;

import java.util.List;

public interface TelegramService {

    interface UploadCallback {
        void onSuccess(TelegramImage image);

        void onError(String errorMessage);
    }

    interface DownloadCallback {
        void onSuccess(byte[] imageData, String filePath);

        void onError(String errorMessage);
    }

    interface RetrieveImagesCallback {
        void onSuccess(List<TelegramImage> images);

        void onError(String errorMessage);
    }

    void uploadImage(byte[] imageData, UploadCallback callback);

    void getFileInfo(String fileId, DownloadCallback callback);

    void downloadFile(String filePath, DownloadCallback callback);

    void retrieveImages(RetrieveImagesCallback callback);
}
