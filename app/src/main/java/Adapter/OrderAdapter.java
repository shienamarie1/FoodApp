package Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.example.fooddeliveryapp.R;

import Model.Order;
import Network.ApiService;
import Network.BasicResponse;
import Network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    List<Order> orders;
    Context context;

    public OrderAdapter(List<Order> orders, Context context) {
        this.orders = orders;
        this.context = context;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, address, status;
        Button btnDelivered;

        public ViewHolder(View view) {
            super(view);
            name = view.findViewById(R.id.txtName);
            address = view.findViewById(R.id.txtAddress);
            status = view.findViewById(R.id.txtStatus);
            btnDelivered = view.findViewById(R.id.btnAccept);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        Order order = orders.get(position);

        holder.name.setText("Customer: " + order.customer_name);
        holder.address.setText("Address: " + order.address);
        holder.status.setText("Status: " + order.status);

        if ("Delivered".equals(order.status)) {
            holder.btnDelivered.setVisibility(View.GONE);
        } else {
            holder.btnDelivered.setVisibility(View.VISIBLE);
        }

        holder.btnDelivered.setOnClickListener(v -> {

            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            Order currentOrder = orders.get(pos);

            ApiService api = RetrofitClient.getClient().create(ApiService.class);

            api.updateStatus(String.valueOf(currentOrder.id), "Delivered")
                    .enqueue(new Callback<BasicResponse>() {

                        @Override
                        public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {

                            if (response.isSuccessful() && response.body() != null) {

                                if (response.body().isSuccess()) {

                                    currentOrder.status = "Delivered";
                                    notifyItemChanged(pos);

                                    Toast.makeText(context,
                                            "Order marked as Delivered",
                                            Toast.LENGTH_SHORT).show();

                                } else {
                                    Toast.makeText(context,
                                            "Failed: " + response.body().getMessage(),
                                            Toast.LENGTH_SHORT).show();
                                }

                            } else {
                                Toast.makeText(context,
                                        "Server Error",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<BasicResponse> call, Throwable t) {
                            Toast.makeText(context,
                                    "Network Error: " + t.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    @Override
    public int getItemCount() {
        return orders != null ? orders.size() : 0;
    }
}