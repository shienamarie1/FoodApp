package com.example.fooddeliveryapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import Model.User;
import Network.ApiService;
import Network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {
    LinearLayout navHome, navOrders, navProfile;
    TextView txtName, txtEmail, txtPhone, txtWallet;
    Button btnLogout;
    int riderId = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.profile);

        txtName = findViewById(R.id.txtName);
        txtEmail = findViewById(R.id.txtEmail);
        txtPhone = findViewById(R.id.txtPhone);
        txtWallet = findViewById(R.id.txtWallet);
        btnLogout = findViewById(R.id.btnLogout);
        
        navHome = findViewById(R.id.navHome);
        navOrders = findViewById(R.id.navOrders);
        navProfile = findViewById(R.id.navProfile);

        // Get riderId from previous activity or keep default for testing
        riderId = getIntent().getIntExtra("user_id", 1);

        loadProfileData();

        btnLogout.setOnClickListener(v -> {
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // NAVIGATION
        navHome.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, RiderDashboardActivity.class);
            intent.putExtra("user_id", riderId);
            startActivity(intent);
            finish();
        });

        navOrders.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, OrderListActivity.class);
            intent.putExtra("user_id", riderId);
            startActivity(intent);
            finish();
        });

        navProfile.setOnClickListener(v -> {
            // Already in Profile, just refresh data
            loadProfileData();
        });
    }

    private void loadProfileData() {
        ApiService api = RetrofitClient.getClient().create(ApiService.class);
        
        api.getUserProfile(String.valueOf(riderId)).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    txtName.setText(user.getName());
                    txtEmail.setText(user.getEmail());
                    txtPhone.setText(user.getPhone());
                    txtWallet.setText("₱" + user.getWalletBalance());
                } else {
                    Toast.makeText(ProfileActivity.this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(ProfileActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
