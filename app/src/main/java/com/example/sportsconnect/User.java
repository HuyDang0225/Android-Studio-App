package com.example.sportsconnect;

public class User {
    private String name;
    private String address;
    private String favoriteSport;
    private String photoUrl;

    private int gamesJoined;
    private int gamesHosted;

    public int getGamesJoined() { return gamesJoined; }
    public void setGamesJoined(int gamesJoined) { this.gamesJoined = gamesJoined; }

    public int getGamesHosted() { return gamesHosted; }
    public void setGamesHosted(int gamesHosted) { this.gamesHosted = gamesHosted; }
    public User() {
        // Required empty constructor for Firestore deserialization
    }

    public User(String name, String photoUrl) {
        this.name = name;
        this.photoUrl = photoUrl;
    }

    public User(String name, String address, String favoriteSport, String photoUrl) {
        this.name = name;
        this.address = address;
        this.favoriteSport = favoriteSport;
        this.photoUrl = photoUrl;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getFavoriteSport() {
        return favoriteSport;
    }

    public void setFavoriteSport(String favoriteSport) {
        this.favoriteSport = favoriteSport;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }
}