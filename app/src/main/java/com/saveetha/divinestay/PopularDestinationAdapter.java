package com.saveetha.divinestay;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class PopularDestinationAdapter extends RecyclerView.Adapter<PopularDestinationAdapter.ViewHolder> {

    private final Context context;
    private final List<PopularDestination> destinationList;
    private final OnDestinationClickListener listener;

    public interface OnDestinationClickListener {
        void onDestinationClick(PopularDestination destination);
    }

    public PopularDestinationAdapter(Context context, List<PopularDestination> destinationList, OnDestinationClickListener listener) {
        this.context = context;
        this.destinationList = destinationList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_popular_destination, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PopularDestination destination = destinationList.get(position);

        holder.destinationName.setText(destination.getTitle());
        holder.destinationLocation.setText(destination.getLocation());

        Glide.with(context)
                .load(destination.getImageUrl())
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.error_image)
                .into(holder.destinationImage);

        holder.itemView.setOnClickListener(v -> listener.onDestinationClick(destination));
    }

    @Override
    public int getItemCount() {
        return destinationList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView destinationImage;
        TextView destinationName;
        TextView destinationLocation;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            destinationImage = itemView.findViewById(R.id.destinationImage);
            destinationName = itemView.findViewById(R.id.destinationName);
            destinationLocation = itemView.findViewById(R.id.destinationLocation);
        }
    }
}
