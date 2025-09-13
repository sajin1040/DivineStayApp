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
    private boolean isFavourite;

    // Full constructor (e.g., used in FavouritesActivity)
    public HotelModel(String id, String name, String location, String imageUrl,
                      String price, String description, String facilities,
                      String contact, boolean isFavourite) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.imageUrl = imageUrl;
        this.price = price;
        this.description = description;
        this.facilities = facilities;
        this.contact = contact;
        this.isFavourite = isFavourite;
        this.rating = null;  // Initialize rating to null or default
    }

    // Short constructor (e.g., used in NearbyHotelsActivity)
    public HotelModel(String id, String name, String location, String imageUrl,
                      String price, boolean isFavourite) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.imageUrl = imageUrl;
        this.price = price;
        this.isFavourite = isFavourite;
        this.description = null;
        this.facilities = null;
        this.contact = null;
        this.rating = null;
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
}
