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
    private final boolean isFavouriteView;  // Default false if not passed

    public interface OnFavoriteClickListener {
        void onFavoriteClick(int position, HotelModel hotelModel);
    }

    // Constructor for NearbyHotelsActivity
    public NearbyHotelsAdapter(Context context, ArrayList<HotelModel> hotelList, OnFavoriteClickListener listener) {
        this(context, hotelList, listener, false);
    }

    // Constructor for FavouritesActivity (or when we don't show fav button)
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

        // Load image with fallback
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

        // Item click → open details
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
        TextView txtName, txtLocation;
        ImageView btnFavorite;;

        public HotelViewHolder(@NonNull View itemView) {
            super(itemView);
            imgHotel = itemView.findViewById(R.id.imageHotel);
            txtName = itemView.findViewById(R.id.textHotelName);
            txtLocation = itemView.findViewById(R.id.textHotelLocation);
            btnFavorite = itemView.findViewById(R.id.iconFav);
        }
    }
}
