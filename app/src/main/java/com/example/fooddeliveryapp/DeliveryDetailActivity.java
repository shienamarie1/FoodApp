package com.example.fooddeliveryapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import Network.ApiService;
import Network.BasicResponse;
import Network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DeliveryDetailActivity extends AppCompatActivity {

    TextView txtCustomerName, txtAddress, txtPhone, txtTotal;
    LinearLayout navHome, navOrders, navDelivery, navProfile;
    Button btnNavigate, btnDelivered;

    String orderId, address;
    int riderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.out_of_delivery);

        // INIT UI
        txtCustomerName = findViewById(R.id.txtCustomerName);
        txtAddress = findViewById(R.id.txtAddress);
        txtPhone = findViewById(R.id.txtPhone);
        txtTotal = findViewById(R.id.txtTotal);

        btnNavigate = findViewById(R.id.btnNavigate);
        btnDelivered = findViewById(R.id.btnDelivered);

        navHome = findViewById(R.id.navHome);
        navOrders = findViewById(R.id.navOrders);
        navDelivery = findViewById(R.id.navDelivery);
        navProfile = findViewById(R.id.navProfile);

        // GET INTENT DATA
        orderId = getIntent().getStringExtra("order_id");
        String name = getIntent().getStringExtra("customer_name");
        address = getIntent().getStringExtra("address");
        String phone = getIntent().getStringExtra("phone");
        String total = getIntent().getStringExtra("total");

        riderId = getIntent().getIntExtra("user_id", 1);

        // SET DATA
        txtCustomerName.setText(name != null ? name : "No name");
        txtAddress.setText(address != null ? address : "No address");
        txtPhone.setText(phone != null ? phone : "No phone");
        txtTotal.setText("Total: ₱" + (total != null ? total : "0"));

        // =========================
        // NAVIGATE (GOOGLE MAPS)
        // =========================
        btnNavigate.setOnClickListener(v -> {

            if (address == null || address.trim().isEmpty()) {
                Toast.makeText(this, "No address available", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                // DIRECT NAVIGATION
                Uri uri = Uri.parse(
                        "https://www.google.com/maps/dir/?api=1&destination=" +
                                Uri.encode(address)
                );

                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                intent.setPackage("com.google.android.apps.maps");

                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    // FALLBACK BROWSER
                    Intent fallback = new Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(address))
                    );
                    startActivity(fallback);
                }

            } catch (Exception e) {
                Toast.makeText(this, "Cannot open Maps", Toast.LENGTH_SHORT).show();
            }
        });

        // =========================
        // MARK AS DELIVERED
        // =========================
        btnDelivered.setOnClickListener(v -> updateStatusToDelivered());


        FloatingHelper.setup(this,
                riderId,
                navHome,
                navOrders,
                navDelivery,
                navProfile
        );
    }

    // =========================
    // SIMPLE NAV METHOD
    // =========================
    private void go(Class<?> activity) {
        Intent intent = new Intent(this, activity);
        intent.putExtra("user_id", riderId);
        startActivity(intent);
        finish();
    }

    // =========================
    // UPDATE STATUS API
    // =========================
    private void updateStatusToDelivered() {

        ApiService api = RetrofitClient.getClient().create(ApiService.class);

        api.updateStatus(orderId, "Delivered")
                .enqueue(new Callback<BasicResponse>() {

                    @Override
                    public void onResponse(Call<BasicResponse> call,
                                           Response<BasicResponse> response) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isSuccess()) {

                            Toast.makeText(
                                    DeliveryDetailActivity.this,
                                    "Order Delivered!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            // ❗ IMPORTANT FIX:
                            // DO NOT REDIRECT (this prevents dashboard reset issue)
                            btnDelivered.setText("Delivered ✓");
                            btnDelivered.setEnabled(false);

                        } else {
                            Toast.makeText(
                                    DeliveryDetailActivity.this,
                                    "Failed to update status",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<BasicResponse> call,
                                          Throwable t) {

                        Toast.makeText(
                                DeliveryDetailActivity.this,
                                "Error: " + t.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }
}