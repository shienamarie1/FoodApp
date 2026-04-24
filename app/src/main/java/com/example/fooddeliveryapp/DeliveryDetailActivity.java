package com.example.fooddeliveryapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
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
    Button btnNavigate, btnDelivered;
    String orderId, address;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.out_of_delivery);

        txtCustomerName = findViewById(R.id.txtCustomerName);
        txtAddress = findViewById(R.id.txtAddress);
        txtPhone = findViewById(R.id.txtPhone);
        txtTotal = findViewById(R.id.txtTotal);
        btnNavigate = findViewById(R.id.btnNavigate);
        btnDelivered = findViewById(R.id.btnDelivered);

        // Get data from intent
        orderId = getIntent().getStringExtra("order_id");
        String name = getIntent().getStringExtra("customer_name");
        address = getIntent().getStringExtra("address");
        String phone = getIntent().getStringExtra("phone");
        String total = getIntent().getStringExtra("total");

        // Set data to views
        txtCustomerName.setText(name);
        txtAddress.setText(address);
        txtPhone.setText(phone);
        txtTotal.setText("Total: ₱" + total);

        // 🔹 OPEN MAPS BUTTON LOGIC
        btnNavigate.setOnClickListener(v -> {
            if (address != null && !address.isEmpty()) {
                // Creates an Intent that will load a map to the specified address
                Uri gmmIntentUri = Uri.parse("google.navigation:q=" + Uri.encode(address));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");

                // Check if Google Maps is installed
                if (mapIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(mapIntent);
                } else {
                    // Fallback to any map app if Google Maps is not installed
                    Intent fallbackIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(address)));
                    startActivity(fallbackIntent);
                }
            } else {
                Toast.makeText(this, "Address not available", Toast.LENGTH_SHORT).show();
            }
        });

        btnDelivered.setOnClickListener(v -> {
            updateStatusToDelivered();
        });
    }

    private void updateStatusToDelivered() {
        ApiService api = RetrofitClient.getClient().create(ApiService.class);
        api.updateStatus(orderId, "Delivered").enqueue(new Callback<BasicResponse>() {
            @Override
            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(DeliveryDetailActivity.this, "Order Delivered!", Toast.LENGTH_SHORT).show();
                    // Go to success screen
                    startActivity(new Intent(DeliveryDetailActivity.this, DeliveredSuccessActivity.class));
                    finish();
                } else {
                    Toast.makeText(DeliveryDetailActivity.this, "Failed to update status", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BasicResponse> call, Throwable t) {
                Toast.makeText(DeliveryDetailActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
