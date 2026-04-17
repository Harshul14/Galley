package com.dot.gallery.core.telegram.data.model;

public class TelegramImage {
    private final String fileId;
    private final int messageId;

    public TelegramImage(String fileId, int messageId) {
        this.fileId = fileId;
        this.messageId = messageId;
    }

    public String getFileId() {
        return fileId;
    }

    public int getMessageId() {
        return messageId;
    }
}
