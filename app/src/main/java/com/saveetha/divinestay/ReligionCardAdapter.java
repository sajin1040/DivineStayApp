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

public class ReligionCardAdapter extends RecyclerView.Adapter<ReligionCardAdapter.ReligionViewHolder> {

    private final Context context;
    private final List<ReligionCard> religionList;
    private final OnReligionClickListener listener;

    public interface OnReligionClickListener {
        void onReligionClick(ReligionCard religion);
    }

    public ReligionCardAdapter(Context context, List<ReligionCard> religionList, OnReligionClickListener listener) {
        this.context = context;
        this.religionList = religionList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReligionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_religion_card, parent, false);
        return new ReligionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReligionViewHolder holder, int position) {
        ReligionCard religion = religionList.get(position);
        holder.religionName.setText(religion.getReligionName());

        Glide.with(context)
                .load(religion.getImageUrl() + "?v=" + System.currentTimeMillis()) // cache-busting trick
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.error_image)
                .skipMemoryCache(true) // skip memory cache
                .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.NONE) // skip disk cache
                .into(holder.religionImage);


        holder.itemView.setOnClickListener(v -> listener.onReligionClick(religion));
    }

    @Override
    public int getItemCount() {
        return religionList.size();
    }

    public static class ReligionViewHolder extends RecyclerView.ViewHolder {
        ImageView religionImage;
        TextView religionName;

        public ReligionViewHolder(@NonNull View itemView) {
            super(itemView);
            religionImage = itemView.findViewById(R.id.religionImage);
            religionName = itemView.findViewById(R.id.religionName);
        }
    }
}

