package com.saveetha.divinestay.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.saveetha.divinestay.R;
import com.saveetha.divinestay.SearchResultsActivity;
import java.util.List;

public class RecentSearchAdapter extends RecyclerView.Adapter<RecentSearchAdapter.ViewHolder> {

    private final Context context;
    private final List<String> recentSearches;

    public RecentSearchAdapter(Context context, List<String> recentSearches) {
        this.context = context;
        this.recentSearches = recentSearches;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recent_search, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String query = recentSearches.get(position);
        holder.placeTitle.setText(query);
        holder.placeLocation.setText("Location / Hotel / Temple");

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, SearchResultsActivity.class);
            intent.putExtra("query", query);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return recentSearches.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView placeTitle, placeLocation;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            placeTitle = itemView.findViewById(R.id.placeTitle);
            placeLocation = itemView.findViewById(R.id.placeLocation);
        }
    }
}
