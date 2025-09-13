package com.saveetha.divinestay;

public class PopularDestination {

    private String placeId;   // <-- Added
    private String title;
    private String location;
    private String imageUrl;

    public PopularDestination(String placeId, String title, String location, String imageUrl) {
        this.placeId = placeId; // <-- store it
        this.title = title;
        this.location = location;
        this.imageUrl = imageUrl;
    }

    public String getPlaceId() {
        return placeId;
    }

    public String getTitle() {
        return title;
    }

    public String getLocation() {
        return location;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
