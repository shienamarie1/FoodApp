package com.example.fooddeliveryapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import Adapter.OrderAdapter;
import Model.Order;
import Network.ApiService;
import Network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderListActivity extends AppCompatActivity {
    LinearLayout navHome, navOrders, navProfile;
    RecyclerView recyclerView;
    int riderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.order_list);

        // 1. Initialize Views
        recyclerView = findViewById(R.id.recyclerOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        navHome = findViewById(R.id.navHome);
        navOrders = findViewById(R.id.navOrders);
        navProfile = findViewById(R.id.navProfile);

        // 2. Get Rider ID from Intent
        riderId = getIntent().getIntExtra("user_id", 1);

        // 3. Load Data
        fetchOrders();

        // 4. Navigation Logic
        navHome.setOnClickListener(v -> {
            Intent intent = new Intent(OrderListActivity.this, RiderDashboardActivity.class);
            intent.putExtra("user_id", riderId);
            startActivity(intent);
            finish();
        });

        navOrders.setOnClickListener(v -> {
            // Already in OrderListActivity, just refresh
            fetchOrders();
        });

        navProfile.setOnClickListener(v -> {
            Intent intent = new Intent(OrderListActivity.this, ProfileActivity.class);
            intent.putExtra("user_id", riderId);
            startActivity(intent);
            finish();
        });
    }

    private void fetchOrders() {
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);

        // ✅ Use getRiderOrders(riderId) instead of getOrders()
        apiService.getRiderOrders(String.valueOf(riderId)).enqueue(new Callback<List<Order>>() {
            @Override
            public void onResponse(Call<List<Order>> call, Response<List<Order>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Order> orders = response.body();
                    OrderAdapter adapter = new OrderAdapter(orders, OrderListActivity.this);
                    recyclerView.setAdapter(adapter);
                } else {
                    Toast.makeText(OrderListActivity.this, "No assigned orders found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Order>> call, Throwable t) {
                Log.e("API_ERROR", t.getMessage() != null ? t.getMessage() : "Unknown error");
                Toast.makeText(OrderListActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
