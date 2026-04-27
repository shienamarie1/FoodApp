package Adapter;

import android.content.Context;
import android.content.Intent; // FIXED: missing import
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.example.fooddeliveryapp.DeliveryDetailActivity; // FIXED: missing import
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

        TextView name, address, status, price;
        Button btnDelivered;

        public ViewHolder(View view) {
            super(view);

            name = view.findViewById(R.id.txtName);
            address = view.findViewById(R.id.txtAddress);
            status = view.findViewById(R.id.txtStatus);
            price = view.findViewById(R.id.txtPrice);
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
        holder.price.setText("Total: ₱" + order.total);

        if (order.status != null) {

            String s = order.status.toLowerCase();

            if (s.contains("pending")) {
                holder.status.setText("Pending");
                holder.status.setBackgroundResource(R.drawable.status_pending);

            } else if (s.contains("out")) {
                holder.status.setText("Out for Delivery");
                holder.status.setBackgroundResource(R.drawable.status_pending);

            } else if (s.contains("delivered")) {
                holder.status.setText("Delivered");
                holder.status.setBackgroundResource(R.drawable.status_delivered);

            } else {
                holder.status.setText(order.status);
            }
        }

        // Hide button if already delivered
        if (order.status != null &&
                order.status.equalsIgnoreCase("Delivered")) {

            holder.btnDelivered.setVisibility(View.GONE);

        } else {
            holder.btnDelivered.setVisibility(View.VISIBLE);
        }

        holder.btnDelivered.setOnClickListener(v -> {

            int pos = holder.getAdapterPosition();

            if (pos == RecyclerView.NO_POSITION) return;

            Order currentOrder = orders.get(pos);

            ApiService api =
                    RetrofitClient.getClient().create(ApiService.class);

            // Update to Out for Delivery
            api.updateStatus(
                    String.valueOf(currentOrder.id),
                    "Out for Delivery"
            ).enqueue(new Callback<BasicResponse>() {

                @Override
                public void onResponse(Call<BasicResponse> call,
                                       Response<BasicResponse> response) {

                    if (response.isSuccessful()
                            && response.body() != null
                            && response.body().isSuccess()) {

                        currentOrder.status = "Out for Delivery";
                        notifyItemChanged(pos);

                        Toast.makeText(context,
                                "Order Accepted",
                                Toast.LENGTH_SHORT).show();

                        // Open Delivery Page
                        Intent intent = new Intent(
                                context,
                                DeliveryDetailActivity.class
                        );

                        intent.putExtra("order_id",
                                String.valueOf(currentOrder.id));

                        intent.putExtra("customer_name",
                                currentOrder.customer_name);

                        intent.putExtra("address",
                                currentOrder.address);

                        intent.putExtra("phone",
                                currentOrder.contact);

                        intent.putExtra("total",
                                currentOrder.total);

                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                        context.startActivity(intent);

                    } else {

                        Toast.makeText(context,
                                "Failed to accept order",
                                Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<BasicResponse> call,
                                      Throwable t) {

                    Toast.makeText(context,
                            "Network Error: " + t.getMessage(),
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
    }public void updateList(List<Order> newList) {
        this.orders.clear();
        this.orders.addAll(newList);
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return orders != null ? orders.size() : 0;
    }
}