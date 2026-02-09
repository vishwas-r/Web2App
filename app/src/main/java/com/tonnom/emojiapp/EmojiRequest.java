package com.tonnom.emojiapp;

import com.google.gson.annotations.SerializedName;

public class EmojiRequest {
    @SerializedName("from_pseudo")
    private String fromPseudo;

    @SerializedName("to_pseudo")
    private String toPseudo;

    @SerializedName("emoji")
    private String emoji;

    public EmojiRequest(String fromPseudo, String toPseudo, String emoji) {
        this.fromPseudo = fromPseudo;
        this.toPseudo = toPseudo;
        this.emoji = emoji;
    }
}
