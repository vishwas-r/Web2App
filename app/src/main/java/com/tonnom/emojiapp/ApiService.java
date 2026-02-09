package com.tonnom.emojiapp;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiService {
    @POST("/register")
    Call<Void> registerUser(@Body User user);

    @GET("/search/{pseudo}")
    Call<Void> searchUser(@Path("pseudo") String pseudo);

    @POST("/send")
    Call<Void> sendEmoji(@Body EmojiRequest request);
}
