package com.example.fooddeliveryapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import Adapter.OrderAdapter;
import Model.Order;
import Network.ApiService;
import Network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RiderDashboardActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    OrderAdapter adapter;

    LinearLayout navHome, navOrders,navDelivery, navProfile;

    TextView txtAssignedCount, txtDeliveredCount;

    int riderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rider_dashboard);

        recyclerView = findViewById(R.id.recyclerOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        txtAssignedCount = findViewById(R.id.txtAssignedCount);
        txtDeliveredCount = findViewById(R.id.txtDeliveredCount);

        navHome = findViewById(R.id.navHome);
        navOrders = findViewById(R.id.navOrders);
        navDelivery = findViewById(R.id.navDelivery);
        navProfile = findViewById(R.id.navProfile);

        riderId = getIntent().getIntExtra("user_id", 1);

        loadOrders();

        navHome.setOnClickListener(v -> loadOrders());

        FloatingHelper.setup(this,
                riderId,
                navHome,
                navOrders,
                navDelivery,
                navProfile
        );

    }
    @Override
    protected void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {

        ApiService api = RetrofitClient.getClient().create(ApiService.class);

        Log.d("API_DEBUG", "Fetching orders for Rider ID: " + riderId);

        api.getRiderOrders(String.valueOf(riderId))
                .enqueue(new Callback<List<Order>>() {

                    @Override
                    public void onResponse(Call<List<Order>> call,
                                           Response<List<Order>> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            List<Order> allOrders = response.body();

                            Log.d("API_DEBUG", "Orders received: " + allOrders.size());

                            List<Order> displayList = new ArrayList<>();

                            int assignedCount = 0;
                            int deliveredCount = 0;

                            for (Order o : allOrders) {

                                String status = o.status != null
                                        ? o.status.toLowerCase()
                                        : "";

                                if (status.contains("cancelled")) continue;

                                // ✔ ALWAYS show orders
                                displayList.add(o);

                                if (status.contains("delivered")) {
                                    deliveredCount++;
                                } else {
                                    assignedCount++;
                                }
                            }

                            txtAssignedCount.setText(String.valueOf(assignedCount));
                            txtDeliveredCount.setText(String.valueOf(deliveredCount));

                            if (adapter == null) {
                                adapter = new OrderAdapter(displayList, RiderDashboardActivity.this);
                                recyclerView.setAdapter(adapter);
                            } else {
                                adapter.updateList(displayList); // IMPORTANT FIX (see below)
                            }

                        } else {
                            Toast.makeText(RiderDashboardActivity.this,
                                    "Server error",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Order>> call, Throwable t) {
                        Toast.makeText(RiderDashboardActivity.this,
                                "Connection Failed",
                                Toast.LENGTH_SHORT).show();
                    }

                });
    }

}