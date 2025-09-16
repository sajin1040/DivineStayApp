package com.saveetha.divinestay.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.saveetha.divinestay.HotelDetailsActivity;
import com.saveetha.divinestay.R;
import com.saveetha.divinestay.models.HotelModel;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class NearbyHotelsAdapter extends RecyclerView.Adapter<NearbyHotelsAdapter.HotelViewHolder> {

    private final Context context;
    private final ArrayList<HotelModel> hotelList;
    private final OnFavoriteClickListener favoriteClickListener;
    private final boolean isFavouriteView;

    public interface OnFavoriteClickListener {
        void onFavoriteClick(int position, HotelModel hotelModel);
    }

    public NearbyHotelsAdapter(Context context, ArrayList<HotelModel> hotelList, OnFavoriteClickListener listener) {
        this(context, hotelList, listener, false);
    }

    public NearbyHotelsAdapter(Context context, ArrayList<HotelModel> hotelList, OnFavoriteClickListener listener, boolean isFavouriteView) {
        this.context = context;
        this.hotelList = hotelList;
        this.favoriteClickListener = listener;
        this.isFavouriteView = isFavouriteView;
    }

    @NonNull
    @Override
    public HotelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_hotel_result, parent, false);
        return new HotelViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HotelViewHolder holder, int position) {
        HotelModel model = hotelList.get(position);

        holder.txtName.setText(model.getName());
        holder.txtLocation.setText(model.getLocation());
        holder.txtPrice.setText("₹" + model.getPrice());
        holder.textRating.setText(model.getRating() != null && !model.getRating().isEmpty() ? model.getRating() : "N/A");

        // Set distance and duration with fallback if null or empty
        holder.textDuration.setText(model.getDuration() != null && !model.getDuration().isEmpty() ? model.getDuration() : "--");
        holder.textDistance.setText(model.getDistance() != null && !model.getDistance().isEmpty() ? model.getDistance() : "--");

        Picasso.get()
                .load(model.getImageUrl())
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.error_image)
                .into(holder.imgHotel);

        if (isFavouriteView) {
            holder.btnFavorite.setVisibility(View.GONE);
        } else {
            holder.btnFavorite.setVisibility(View.VISIBLE);
            holder.btnFavorite.setImageResource(model.isFavourite() ? R.drawable.ic_favorite_filled : R.drawable.ic_heart_border);
            holder.btnFavorite.setOnClickListener(v -> {
                if (favoriteClickListener != null) {
                    favoriteClickListener.onFavoriteClick(position, model);
                }
            });
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, HotelDetailsActivity.class);
            intent.putExtra("hotel_id", model.getId());
            intent.putExtra("hotel_name", model.getName());
            intent.putExtra("hotel_location", model.getLocation());
            intent.putExtra("hotel_price", model.getPrice());
            intent.putExtra("hotel_image", model.getImageUrl());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return hotelList.size();
    }

    public static class HotelViewHolder extends RecyclerView.ViewHolder {
        ImageView imgHotel;
        TextView txtName, txtLocation, txtPrice, textRating, textDuration, textDistance;
        ImageView btnFavorite;

        public HotelViewHolder(@NonNull View itemView) {
            super(itemView);
            imgHotel = itemView.findViewById(R.id.imageHotel);
            txtName = itemView.findViewById(R.id.textHotelName);
            txtLocation = itemView.findViewById(R.id.textHotelLocation);
            btnFavorite = itemView.findViewById(R.id.iconFav);
            txtPrice = itemView.findViewById(R.id.textPrice);
            textRating = itemView.findViewById(R.id.textRating);

            // New views for distance and duration
            textDuration = itemView.findViewById(R.id.textDuration);
            textDistance = itemView.findViewById(R.id.textDistance);
        }
    }
}
