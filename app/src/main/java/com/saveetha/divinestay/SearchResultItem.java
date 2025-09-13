package com.saveetha.divinestay;

public class SearchResultItem {
    private String name, location, imageUrl;

    public SearchResultItem(String name, String location, String imageUrl) {
        this.name = name;
        this.location = location;
        this.imageUrl = imageUrl;
    }

    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getImageUrl() { return imageUrl; }
}
