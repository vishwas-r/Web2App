package com.tonnom.emojiapp;

import android.Manifest;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.messaging.FirebaseMessaging;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final String PREFS_NAME = "EmojiAppPrefs";
    private static final String KEY_PSEUDO = "pseudo";
    private static final String BASE_URL = "https://your-flask-api-url.com/"; // Replace with actual URL

    private ApiService apiService;
    private String myPseudo;
    private String selectedFriendPseudo = null;

    private TextView tvMyPseudo;
    private EditText etSearchFriend;
    private Button btnSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        requestNotificationPermission();

        tvMyPseudo = findViewById(R.id.tvMyPseudo);
        etSearchFriend = findViewById(R.id.etSearchFriend);
        btnSearch = findViewById(R.id.btnSearch);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        myPseudo = prefs.getString(KEY_PSEUDO, null);

        if (myPseudo == null) {
            showRegistrationDialog();
        } else {
            tvMyPseudo.setText("Pseudo: " + myPseudo);
            updateTokenOnBackend();
        }

        btnSearch.setOnClickListener(v -> searchFriend());

        setupEmojiButtons();
    }

    private void showRegistrationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Bienvenue !");
        builder.setMessage("Choisissez un pseudo unique :");

        final EditText input = new EditText(this);
        builder.setView(input);

        builder.setPositiveButton("OK", (dialog, which) -> {
            String pseudo = input.getText().toString().trim();
            if (!pseudo.isEmpty()) {
                registerUser(pseudo);
            } else {
                Toast.makeText(this, "Le pseudo ne peut pas être vide", Toast.LENGTH_SHORT).show();
                showRegistrationDialog();
            }
        });
        builder.setCancelable(false);
        builder.show();
    }

    private void registerUser(String pseudo) {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                Log.w(TAG, "FCM registration token failed", task.getException());
                return;
            }
            String token = task.getResult();
            User user = new User(pseudo, token);
            apiService.registerUser(user).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        myPseudo = pseudo;
                        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
                        editor.putString(KEY_PSEUDO, myPseudo);
                        editor.apply();
                        tvMyPseudo.setText("Pseudo: " + myPseudo);
                        Toast.makeText(MainActivity.this, "Enregistré avec succès !", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show();
                        showRegistrationDialog();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(MainActivity.this, "Erreur réseau : " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    showRegistrationDialog();
                }
            });
        });
    }

    private void updateTokenOnBackend() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String token = task.getResult();
                apiService.registerUser(new User(myPseudo, token)).enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {}
                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {}
                });
            }
        });
    }

    private void searchFriend() {
        String friendPseudo = etSearchFriend.getText().toString().trim();
        if (friendPseudo.isEmpty()) return;

        apiService.searchUser(friendPseudo).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    selectedFriendPseudo = friendPseudo;
                    Toast.makeText(MainActivity.this, "Ami trouvé : " + friendPseudo, Toast.LENGTH_SHORT).show();
                } else {
                    selectedFriendPseudo = null;
                    Toast.makeText(MainActivity.this, "Ami non trouvé", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupEmojiButtons() {
        int[] ids = {R.id.btnEmoji1, R.id.btnEmoji2, R.id.btnEmoji3, R.id.btnEmoji4, R.id.btnEmoji5, R.id.btnEmoji6};
        for (int id : ids) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> {
                if (selectedFriendPseudo == null) {
                    Toast.makeText(this, "Cherchez d'abord un ami !", Toast.LENGTH_SHORT).show();
                    return;
                }
                sendEmoji(btn.getText().toString());
            });
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    private void sendEmoji(String emoji) {
        EmojiRequest request = new EmojiRequest(myPseudo, selectedFriendPseudo, emoji);
        apiService.sendEmoji(request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "Emoji envoyé !", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Échec de l'envoi", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
