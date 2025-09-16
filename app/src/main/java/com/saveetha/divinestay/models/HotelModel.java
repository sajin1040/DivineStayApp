package com.saveetha.divinestay.models;

public class HotelModel {
    private String id;
    private String name;
    private String location;
    private String imageUrl;
    private String price;
    private String description;
    private String facilities;
    private String rating;
    private String contact;
    private String distance;  // e.g. "300 meters"
    private String duration;  // e.g. "3 mins"

    private boolean isFavourite;

    public HotelModel(String id, String name, String location, String imageUrl,
                      String price, String description, String facilities,
                      String contact, boolean isFavourite, String rating,
                      String distance, String duration) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.imageUrl = imageUrl;
        this.price = price;
        this.description = description;
        this.facilities = facilities;
        this.contact = contact;
        this.isFavourite = isFavourite;
        this.rating = rating;
        this.distance = distance;
        this.duration = duration;
    }

    // Short constructor (e.g., used in NearbyHotelsActivity)
    public HotelModel(String id, String name, String location, String imageUrl,
                      String price, boolean isFavourite) {
        this(id, name, location, imageUrl, price, null, null, null, isFavourite, null, null, null);
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getImageUrl() { return imageUrl; }
    public String getPrice() { return price; }
    public String getDescription() { return description; }
    public String getFacilities() { return facilities; }
    public String getRating() { return rating; }
    public String getContact() { return contact; }
    public String getDistance() { return distance; }
    public String getDuration() { return duration; }
    public boolean isFavourite() { return isFavourite; }

    // Setters
    public void setFavourite(boolean isFavourite) {
        this.isFavourite = isFavourite;
    }
    public void setRating(String rating) {
        this.rating = rating;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setFacilities(String facilities) {
        this.facilities = facilities;
    }
    public void setContact(String contact) {
        this.contact = contact;
    }
    public void setPrice(String price) {
        this.price = price;
    }
    public void setDistance(String distance) {
        this.distance = distance;
    }
    public void setDuration(String duration) {
        this.duration = duration;
    }
}
