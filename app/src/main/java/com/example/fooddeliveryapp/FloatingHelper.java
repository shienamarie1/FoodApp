package com.example.fooddeliveryapp;



import android.app.Activity;
import android.content.Intent;
import android.widget.LinearLayout;

public class FloatingHelper {

    public static void setup(Activity activity,
                             int riderId,
                             LinearLayout home,
                             LinearLayout orders,
                             LinearLayout delivery,
                             LinearLayout profile) {

        home.setOnClickListener(v -> {
            Intent i = new Intent(activity, RiderDashboardActivity.class);
            i.putExtra("user_id", riderId);
            activity.startActivity(i);
            activity.finish();
        });

        orders.setOnClickListener(v -> {
            Intent i = new Intent(activity, OrderListActivity.class);
            i.putExtra("user_id", riderId);
            activity.startActivity(i);
            activity.finish();
        });

        delivery.setOnClickListener(v -> {
            Intent i = new Intent(activity, DeliveryDetailActivity.class);
            i.putExtra("user_id", riderId);
            activity.startActivity(i);
            activity.finish();
        });

        profile.setOnClickListener(v -> {
            Intent i = new Intent(activity, ProfileActivity.class);
            i.putExtra("user_id", riderId);
            activity.startActivity(i);
            activity.finish();
        });
    }
}