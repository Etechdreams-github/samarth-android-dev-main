package com.samarth.textile_sector.Model;

public class ImageModel {

    private String id;

    public String getId() {
        return id;
    }

    public String getImagePath() {
        return imagePath;
    }

    private String imagePath;
    public void setId(String id) {
        this.id = id;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}
