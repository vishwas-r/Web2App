package com.tonnom.emojiapp;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final String PREFS_NAME = "EmojiAppPrefs";
    private static final String KEY_PSEUDO = "pseudo";

    private FirebaseFirestore db;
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

        db = FirebaseFirestore.getInstance();
        FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build();
        db.setFirestoreSettings(settings);
        tvMyPseudo = findViewById(R.id.tvMyPseudo);
        etSearchFriend = findViewById(R.id.etSearchFriend);
        btnSearch = findViewById(R.id.btnSearch);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        myPseudo = prefs.getString(KEY_PSEUDO, null);

        if (myPseudo == null) {
            showRegistrationDialog();
        } else {
            tvMyPseudo.setText("Pseudo: " + myPseudo);
            updateTokenInFirestore();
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
                checkPseudoAndRegister(pseudo);
            } else {
                Toast.makeText(this, "Le pseudo ne peut pas être vide", Toast.LENGTH_SHORT).show();
                showRegistrationDialog();
            }
        });
        builder.setCancelable(false);
        builder.show();
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    private void checkPseudoAndRegister(String pseudo) {
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "Pas de connexion internet. Vérifiez votre réseau.", Toast.LENGTH_LONG).show();
            return;
        }
        db.collection("users").document(pseudo).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document.exists()) {
                    Toast.makeText(this, "Ce pseudo est déjà pris", Toast.LENGTH_SHORT).show();
                    showRegistrationDialog();
                } else {
                    registerUser(pseudo);
                }
            } else {
                String error = task.getException() != null ? task.getException().getMessage() : "Erreur inconnue";
                Log.e(TAG, "Firestore error: " + error);
                Toast.makeText(this, "Erreur : " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void registerUser(String pseudo) {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                Log.w(TAG, "FCM registration token failed", task.getException());
                return;
            }
            String token = task.getResult();
            Map<String, Object> user = new HashMap<>();
            user.put("pseudo", pseudo);
            user.put("fcm_token", token);

            db.collection("users").document(pseudo).set(user)
                    .addOnSuccessListener(aVoid -> {
                        myPseudo = pseudo;
                        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
                        editor.putString(KEY_PSEUDO, myPseudo);
                        editor.apply();
                        tvMyPseudo.setText("Pseudo: " + myPseudo);
                        Toast.makeText(MainActivity.this, "Enregistré avec succès !", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Registration error", e);
                        Toast.makeText(MainActivity.this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }

    private void updateTokenInFirestore() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String token = task.getResult();
                db.collection("users").document(myPseudo).update("fcm_token", token);
            }
        });
    }

    private void searchFriend() {
        String friendPseudo = etSearchFriend.getText().toString().trim();
        if (friendPseudo.isEmpty()) return;

        if (!isNetworkAvailable()) {
            Toast.makeText(this, "Connexion perdue.", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("users").document(friendPseudo).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                if (task.getResult().exists()) {
                    selectedFriendPseudo = friendPseudo;
                    Toast.makeText(MainActivity.this, "Ami trouvé : " + friendPseudo, Toast.LENGTH_SHORT).show();
                } else {
                    selectedFriendPseudo = null;
                    Toast.makeText(MainActivity.this, "Ami non trouvé", Toast.LENGTH_SHORT).show();
                }
            } else {
                String error = task.getException() != null ? task.getException().getMessage() : "Erreur inconnue";
                Toast.makeText(MainActivity.this, "Erreur recherche : " + error, Toast.LENGTH_LONG).show();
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
                sendEmojiNotification(btn.getText().toString());
            });
        }
    }

    private void sendEmojiNotification(String emoji) {
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "Impossible d'envoyer : pas d'internet.", Toast.LENGTH_SHORT).show();
            return;
        }
        Map<String, Object> notification = new HashMap<>();
        notification.put("from_pseudo", myPseudo);
        notification.put("to_pseudo", selectedFriendPseudo);
        notification.put("emoji", emoji);
        notification.put("timestamp", System.currentTimeMillis());

        db.collection("notifications").add(notification)
                .addOnSuccessListener(documentReference -> Toast.makeText(MainActivity.this, "Emoji envoyé !", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Send error", e);
                    Toast.makeText(MainActivity.this, "Erreur d'envoi : " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }
}
