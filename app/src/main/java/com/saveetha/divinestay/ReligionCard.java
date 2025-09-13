package com.saveetha.divinestay;

public class ReligionCard {
    private int religionId;
    private String religionName;
    private String imageUrl;

    public ReligionCard(int religionId, String religionName, String imageUrl) {
        this.religionId = religionId;
        this.religionName = religionName;
        this.imageUrl = imageUrl;
    }

    public int getReligionId() {
        return religionId;
    }

    public String getReligionName() {
        return religionName;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
