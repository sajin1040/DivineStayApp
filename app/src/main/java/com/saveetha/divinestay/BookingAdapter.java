package com.saveetha.divinestay;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    public interface OnBookingClickListener {
        void onBookingClick(BookingModel booking);
    }

    private List<BookingModel> bookings;
    private OnBookingClickListener listener;

    public BookingAdapter(List<BookingModel> bookings, OnBookingClickListener listener) {
        this.bookings = bookings;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking_card, parent, false);
        return new BookingViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        BookingModel booking = bookings.get(position);
        holder.txtHotelName.setText(booking.getHotelName());
        holder.txtLocation.setText(booking.getLocation());
        holder.txtRating.setText(booking.getRating());

        // ✅ Show total price instead of price/night
        holder.txtTotalPrice.setText("₹" + booking.getTotalPrice());

        holder.txtDates.setText(booking.getCheckinDate() + " - " + booking.getCheckoutDate());
        holder.txtGuest.setText(booking.getGuests());

        Glide.with(holder.itemView.getContext())
                .load(booking.getImageUrl())
                .into(holder.hotelImage);

        holder.itemView.setOnClickListener(v -> listener.onBookingClick(booking));
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        ImageView hotelImage;
        TextView txtHotelName, txtRating, txtLocation,
                txtTotalPrice, txtDates, txtGuest;

        BookingViewHolder(View itemView) {
            super(itemView);
            hotelImage = itemView.findViewById(R.id.hotelImage);
            txtHotelName = itemView.findViewById(R.id.txtHotelName);
            txtRating = itemView.findViewById(R.id.txtRating);
            txtLocation = itemView.findViewById(R.id.txtLocation);
            txtTotalPrice = itemView.findViewById(R.id.txtTotalPrice);
            txtDates = itemView.findViewById(R.id.txtDates);
            txtGuest = itemView.findViewById(R.id.txtGuest);
        }
    }
}
