package com.saveetha.divinestay;

public class PlaceModel {
    private final String id;
    private final String religionId;
    private final String name;
    private final String state;
    private final String imageUrl;

    public PlaceModel(String id, String religionId, String name, String state, String imageUrl) {
        this.id = id;
        this.religionId = religionId;
        this.name = name;
        this.state = state;
        this.imageUrl = imageUrl;
    }

    public String getId() {
        return id;
    }

    public String getReligionId() {
        return religionId;
    }

    public String getName() {
        return name;
    }

    public String getState() {
        return state;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
