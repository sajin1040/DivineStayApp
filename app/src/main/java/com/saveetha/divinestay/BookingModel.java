package com.saveetha.divinestay;

public class BookingModel {
    private String bookingId, hotelName, location, rating, pricePerNight, imageUrl, checkinDate, checkoutDate, guests;
    private double latitude, longitude;
    public BookingModel(String bookingId, String hotelName, String location, String rating, String pricePerNight,
                        String imageUrl, String checkinDate, String checkoutDate, String guests, double latitude, double longitude) {
        this.bookingId = bookingId;
        this.hotelName = hotelName;
        this.location = location;
        this.rating = rating;
        this.pricePerNight = pricePerNight;
        this.imageUrl = imageUrl;
        this.checkinDate = checkinDate;
        this.checkoutDate = checkoutDate;
        this.guests = guests;
        this.latitude = latitude; this.longitude = longitude;
    }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getBookingId() { return bookingId; }
    public String getHotelName() { return hotelName; }
    public String getLocation() { return location; }
    public String getRating() { return rating; }
    public String getPricePerNight() { return pricePerNight; }
    public String getImageUrl() { return imageUrl; }
    public String getCheckinDate() { return checkinDate; }
    public String getCheckoutDate() { return checkoutDate; }
    public String getGuests() { return guests; }
}
