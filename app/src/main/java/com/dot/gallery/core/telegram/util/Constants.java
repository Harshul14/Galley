package com.dot.gallery.core.telegram.util;

public class Constants {
    public static final int REQUEST_READ_STORAGE = 1;
    public static final int REQUEST_PICK_FILE = 2;
    public static final String BOT_TOKEN = "7913532984:AAEbqJl4NsqZH5k5kfycI-PPMdDMfKY8QcE";
    public static final String CHAT_ID = "1224324748";
    public static final String TELEGRAM_API_BASE_URL = "https://api.telegram.org/bot";
    public static final String TELEGRAM_FILE_BASE_URL = "https://api.telegram.org/file/bot";

    private Constants() {
        throw new AssertionError("No instances");
    }
}
