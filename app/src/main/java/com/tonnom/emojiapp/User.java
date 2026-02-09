package com.tonnom.emojiapp;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("pseudo")
    private String pseudo;

    @SerializedName("fcm_token")
    private String fcmToken;

    public User(String pseudo, String fcmToken) {
        this.pseudo = pseudo;
        this.fcmToken = fcmToken;
    }

    public String getPseudo() {
        return pseudo;
    }

    public String getFcmToken() {
        return fcmToken;
    }
}
