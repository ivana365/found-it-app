package com.example.founditapp;

public class Item {

    private int id;
    private String name;
    private String category;
    private String location;
    private String type;
    private String time;
    private int imageRes;
    private String date;
    private String description;
    private String phone;
    private int userId;
    private String photo = "";

    private double lat;
    private double lng;

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }
    public double getLat() { return lat; }
    public void setLat(double lat) { this.lat = lat; }

    public double getLng() { return lng; }
    public void setLng(double lng) { this.lng = lng; }

    public Item(String name, String category, String location, String type,
                String time, int imageRes, String date) {
        this.name = name;
        this.category = category;
        this.location = location;
        this.type = type;
        this.time = time;
        this.imageRes = imageRes;
        this.date = date;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getLocation() { return location; }
    public String getType() { return type; }
    public String getTime() { return time; }
    public int getImageRes() { return imageRes; }
    public String getDate() { return date; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
}