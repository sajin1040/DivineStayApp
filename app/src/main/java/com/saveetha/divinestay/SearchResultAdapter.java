package com.saveetha.divinestay;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class SearchResultAdapter extends RecyclerView.Adapter<SearchResultAdapter.ViewHolder> {
    private Context context;
    private List<SearchResultItem> list;

    public SearchResultAdapter(Context context, List<SearchResultItem> list) {
        this.context = context;
        this.list = list;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_search_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        SearchResultItem item = list.get(position);
        holder.name.setText(item.getName());
        holder.location.setText(item.getLocation());

        // Load image or fallback to placeholder
        String url = item.getImageUrl();
        if (url == null || url.isEmpty()) {
            Glide.with(context).load(R.drawable.placeholder_image).into(holder.image);
        } else {
            Glide.with(context).load(url).placeholder(R.drawable.placeholder_image).into(holder.image);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, location;
        ImageView image;

        public ViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.resultName);
            location = itemView.findViewById(R.id.resultLocation);
            image = itemView.findViewById(R.id.resultImage);
        }
    }
}
