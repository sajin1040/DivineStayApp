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

public class PlaceAdapter extends RecyclerView.Adapter<PlaceAdapter.PlaceViewHolder> {

    private final Context context;
    private final List<PlaceModel> placeList;
    private final OnPlaceClickListener listener;

    // Interface for click handling, passing the clicked PlaceModel
    public interface OnPlaceClickListener {
        void onPlaceClick(PlaceModel place);
    }

    public PlaceAdapter(Context context, List<PlaceModel> placeList, OnPlaceClickListener listener) {
        this.context = context;
        this.placeList = placeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_place, parent, false);
        return new PlaceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        PlaceModel place = placeList.get(position);

        holder.placeName.setText(place.getName());
        holder.placeState.setText(place.getState());

        Glide.with(context)
                .load(place.getImageUrl())
                .placeholder(R.drawable.placeholder_image)  // Ensure these drawable resources exist
                .error(R.drawable.error_image)
                .into(holder.placeImage);

        holder.itemView.setOnClickListener(v -> listener.onPlaceClick(place));
    }

    @Override
    public int getItemCount() {
        return placeList.size();
    }

    public static class PlaceViewHolder extends RecyclerView.ViewHolder {
        ImageView placeImage;
        TextView placeName;
        TextView placeState;

        public PlaceViewHolder(@NonNull View itemView) {
            super(itemView);
            placeImage = itemView.findViewById(R.id.placeImage);
            placeName = itemView.findViewById(R.id.placeName);
            placeState = itemView.findViewById(R.id.placeState);
        }
    }
}
